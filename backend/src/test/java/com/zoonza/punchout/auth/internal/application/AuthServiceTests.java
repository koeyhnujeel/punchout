package com.zoonza.punchout.auth.internal.application;

import com.zoonza.punchout.auth.internal.application.dto.LoginResult;
import com.zoonza.punchout.auth.internal.domain.AuthProvider;
import com.zoonza.punchout.auth.internal.domain.PendingSignup;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.UUID;

import static com.zoonza.punchout.auth.internal.fixture.SocialAccountFixture.googleAccount;
import static com.zoonza.punchout.auth.internal.fixture.TokenPropertiesFixture.REFRESH_TOKEN_TTL;
import static com.zoonza.punchout.auth.internal.fixture.TokenPropertiesFixture.tokenProperties;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class AuthServiceTests {

	private static final UUID USER_ID = UUID.randomUUID();

	private final FakeSocialAccountRepository socialAccountRepository = new FakeSocialAccountRepository();
	private final SpyRefreshTokenRepository refreshTokenRepository = new SpyRefreshTokenRepository();
	private final SpyPendingSignupRepository pendingSignupRepository = new SpyPendingSignupRepository();
	private final AuthService authService = new AuthService(
			socialAccountRepository, refreshTokenRepository, pendingSignupRepository, tokenProperties());

	@BeforeEach
	void 구글_계정_하나를_회원과_연결해_둔다() {
		socialAccountRepository.save(googleAccount(USER_ID, "google-1"));
	}

	@Nested
	@DisplayName("이미 가입한 계정으로 로그인하면")
	class WhenAccountIsLinked {

		@Test
		void 새_리프레시_토큰을_그_회원의_것으로_설정된_기간만큼_저장한다() {
			authService.login("google", "google-1");

			assertThat(refreshTokenRepository.saved()).singleElement().satisfies(saved -> {
				assertThat(saved.userId()).isEqualTo(USER_ID);
				assertThat(saved.ttl()).isEqualTo(REFRESH_TOKEN_TTL);
			});
		}

		@Test
		void 저장한_리프레시_토큰을_로그인_결과로_돌려준다() {
			LoginResult result = authService.login("google", "google-1");

			String savedToken = refreshTokenRepository.saved().getFirst().refreshToken().value();
			assertThat(result).isEqualTo(new LoginResult.LoginCompleted(savedToken));
		}

		@Test
		void 가입_대기_정보는_남기지_않는다() {
			authService.login("google", "google-1");

			assertThat(pendingSignupRepository.saved()).isEmpty();
		}
	}

	@Nested
	@DisplayName("처음 보는 계정으로 로그인하면")
	class WhenAccountIsUnknown {

		@Test
		void 가입을_마칠_수_있도록_확인된_계정_정보를_10분_동안_보관한다() {
			authService.login("google", "google-2");

			assertThat(pendingSignupRepository.saved()).singleElement().satisfies(saved -> {
				assertThat(saved.pendingSignup()).isEqualTo(new PendingSignup(AuthProvider.GOOGLE, "google-2"));
				assertThat(saved.ttl()).isEqualTo(Duration.ofMinutes(10));
			});
		}

		@Test
		void 저장한_정보를_찾을_수_있는_가입_키를_돌려준다() {
			LoginResult result = authService.login("google", "google-2");

			String savedKey = pendingSignupRepository.saved().getFirst().signupKey();
			assertThat(result).isEqualTo(new LoginResult.SignupRequired(savedKey));
		}

		@Test
		void 같은_계정이어도_가입_키는_매번_새로_만든다() {
			LoginResult first = authService.login("google", "google-2");
			LoginResult second = authService.login("google", "google-2");

			assertThat(first).isNotEqualTo(second);
		}

		@Test
		void 가입을_마치기_전에는_리프레시_토큰을_발급하지_않는다() {
			authService.login("google", "google-2");

			assertThat(refreshTokenRepository.saved()).isEmpty();
		}
	}

	@Test
	void 지원하지_않는_제공자로_로그인하면_아무것도_저장하지_않고_거절한다() {
		assertThatIllegalArgumentException().isThrownBy(() -> authService.login("github", "google-1"))
				.withMessageContaining("github");

		assertThat(refreshTokenRepository.saved()).isEmpty();
		assertThat(pendingSignupRepository.saved()).isEmpty();
	}
}
