package com.zoonza.punchout.auth.internal.application;

import com.zoonza.punchout.auth.internal.application.dto.LoginResult;
import com.zoonza.punchout.auth.internal.application.dto.RefreshResult;
import com.zoonza.punchout.auth.internal.application.dto.SignupCommand;
import com.zoonza.punchout.auth.internal.application.port.out.AccessTokenIssuer;
import com.zoonza.punchout.auth.internal.domain.AuthErrorCode;
import com.zoonza.punchout.auth.internal.domain.AuthProvider;
import com.zoonza.punchout.auth.internal.domain.PendingSignup;
import com.zoonza.punchout.common.error.BusinessException;
import com.zoonza.punchout.user.api.RegisterUserCommand;
import com.zoonza.punchout.user.api.UserFinder;
import com.zoonza.punchout.user.api.UserInfo;
import com.zoonza.punchout.user.api.UserRegistrar;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.zoonza.punchout.auth.internal.fixture.SignupCommandFixture.signupCommand;
import static com.zoonza.punchout.auth.internal.fixture.SocialAccountFixture.googleAccount;
import static com.zoonza.punchout.auth.internal.fixture.TokenPropertiesFixture.REFRESH_TOKEN_TTL;
import static com.zoonza.punchout.auth.internal.fixture.TokenPropertiesFixture.tokenProperties;
import static org.assertj.core.api.Assertions.*;

class AuthServiceTests {

	private static final Instant NOW = Instant.parse("2026-12-24T09:00:00Z");
	private static final UUID USER_ID = UUID.randomUUID();
	private static final UUID NEW_USER_ID = UUID.randomUUID();
	private static final UserInfo USER_INFO = new UserInfo("MEMBER", "jake.exe", LocalTime.of(9, 0), LocalTime.of(17, 30),
			ZoneId.of("America/New_York"));

	private final FakeSocialAccountRepository socialAccountRepository = new FakeSocialAccountRepository();
	private final SpyRefreshTokenRepository refreshTokenRepository = new SpyRefreshTokenRepository();
	private final SpyPendingSignupRepository pendingSignupRepository = new SpyPendingSignupRepository();
	private final List<RegisterUserCommand> registered = new ArrayList<>();
	/** Spy: 회원을 만들라는 요청을 기록하고 정해 둔 회원 id를 돌려준다. */
	private final UserRegistrar spyUserRegistrar = command -> {
		registered.add(command);
		return NEW_USER_ID;
	};
	/** Stub: USER_ID인 회원만 있다고 답한다. */
	private final UserFinder stubUserFinder = userId -> Optional.of(USER_INFO).filter(user -> userId.equals(USER_ID));
	/** Stub: 어떤 역할을 가진 누구의 토큰인지 알아볼 수 있는 값을 돌려준다. */
	private final AccessTokenIssuer stubAccessTokenIssuer = (userId, role) -> role + "-token-of-" + userId;
	private final AuthService authService = new AuthService(
			socialAccountRepository, refreshTokenRepository, pendingSignupRepository,
			stubAccessTokenIssuer, tokenProperties(), spyUserRegistrar, stubUserFinder, Clock.fixed(NOW, ZoneOffset.UTC));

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

	@Nested
	@DisplayName("가입을 마치면")
	class WhenSigningUp {

		private String signupKey;

		@BeforeEach
		void 처음_보는_계정으로_로그인해_가입_키를_받는다() {
			signupKey = ((LoginResult.SignupRequired) authService.login("google", "google-2")).signupKey();
		}

		@Test
		void 입력한_정보로_만든_회원을_구글_계정과_연결한다() {
			SignupCommand command = signupCommand(signupKey);

			authService.signup(command);

			assertThat(registered).containsExactly(new RegisterUserCommand(
					command.workStart(), command.workEnd(), command.timeZone(),
					command.nickname(), command.city(), command.industry()));
			assertThat(socialAccountRepository.findByProviderAndSub(AuthProvider.GOOGLE, "google-2"))
					.hasValueSatisfying(account -> {
						assertThat(account.getUserId()).isEqualTo(NEW_USER_ID);
						assertThat(account.getCreatedAt()).isEqualTo(NOW);
					});
		}

		@Test
		void 바로_로그인되도록_새_회원의_리프레시_토큰을_돌려준다() {
			String refreshToken = authService.signup(signupCommand(signupKey));

			assertThat(refreshTokenRepository.saved()).singleElement().satisfies(saved -> {
				assertThat(saved.userId()).isEqualTo(NEW_USER_ID);
				assertThat(saved.refreshToken().value()).isEqualTo(refreshToken);
				assertThat(saved.ttl()).isEqualTo(REFRESH_TOKEN_TTL);
			});
		}

		@Test
		void 회원을_만들지_못하면_같은_가입_키로_다시_시도할_수_있다() {
			UserRegistrar failingStub = command -> {
				throw new IllegalArgumentException("잘못된 입력");
			};
			AuthService failingService = new AuthService(
					socialAccountRepository, refreshTokenRepository, pendingSignupRepository,
					stubAccessTokenIssuer, tokenProperties(), failingStub, stubUserFinder, Clock.fixed(NOW, ZoneOffset.UTC));

			assertThatIllegalArgumentException()
					.isThrownBy(() -> failingService.signup(signupCommand(signupKey)));

			assertThat(refreshTokenRepository.saved()).isEmpty();
			assertThat(authService.signup(signupCommand(signupKey))).isNotBlank();
		}

		@Test
		void 같은_가입_키로_다시_가입할_수_없다() {
			authService.signup(signupCommand(signupKey));

			assertSignupExpired(signupKey);
			assertThat(registered).hasSize(1);
		}

		@Test
		void 가입_키가_없거나_만료됐으면_회원을_만들지_않고_거절한다() {
			assertSignupExpired(null);
			assertSignupExpired("expired-key");

			assertThat(registered).isEmpty();
		}

		@Test
		void 다른_기기에서_먼저_가입한_계정이면_회원을_또_만들지_않고_이미_가입했다고_알린다() {
			String otherDeviceKey =
					((LoginResult.SignupRequired) authService.login("google", "google-2")).signupKey();
			authService.signup(signupCommand(otherDeviceKey));

			assertSignupRejected(signupKey, AuthErrorCode.ALREADY_SIGNED_UP);
			assertThat(registered).hasSize(1);
		}

		private void assertSignupExpired(String key) {
			assertSignupRejected(key, AuthErrorCode.SIGNUP_EXPIRED);
		}

		private void assertSignupRejected(String key, AuthErrorCode expected) {
			assertThatExceptionOfType(BusinessException.class)
					.isThrownBy(() -> authService.signup(signupCommand(key)))
					.satisfies(e -> assertThat(e.getErrorCode()).isEqualTo(expected));
		}
	}

	@Nested
	@DisplayName("토큰을 재발급하면")
	class WhenRefreshing {

		@Test
		void 액세스_토큰과_새_리프레시_토큰과_회원_정보를_돌려준다() {
			String refreshToken = login("google-1");

			RefreshResult result = authService.refresh(refreshToken);

			assertThat(result.accessToken()).isEqualTo("MEMBER-token-of-" + USER_ID);
			assertThat(result.user()).isEqualTo(USER_INFO);
			assertThat(result.refreshToken()).isNotEqualTo(refreshToken)
					.isEqualTo(refreshTokenRepository.saved().getFirst().refreshToken().value());
		}

		@Test
		void 로그인_유지_기간을_처음부터_다시_세고_옛_토큰은_10초만_더_받아_준다() {
			authService.refresh(login("google-1"));

			assertThat(refreshTokenRepository.saved()).singleElement()
					.satisfies(saved -> assertThat(saved.ttl()).isEqualTo(REFRESH_TOKEN_TTL));
			assertThat(refreshTokenRepository.gracePeriods()).containsExactly(Duration.ofSeconds(10));
		}

		@ParameterizedTest
		@NullSource
		@ValueSource(strings = {"broken", "0b2f4c1e-8f0a-4a53-9d0e-0f4f0c1f2a3b.unknown"})
		void 쿠키가_없거나_모르는_토큰이면_거절한다(String refreshToken) {
			assertSessionExpired(refreshToken);
		}

		@Test
		void 진짜_로그인의_비밀값을_지어낸_토큰이면_거절한다() {
			String familyId = login("google-1").split("\\.")[0];

			assertSessionExpired(familyId + ".forged");
		}

		/** 토큰을 먼저 바꾸면, 새 토큰을 받지 못한 사용자가 나중에 옛 토큰으로 다시 와서 도난으로 잡힌다. */
		@Test
		void 회원을_조회하다_실패하면_토큰을_바꾸지_않아_같은_토큰으로_다시_시도할_수_있다() {
			String refreshToken = login("google-1");
			UserFinder failingStub = userId -> {
				throw new IllegalStateException("DB에 연결할 수 없습니다");
			};
			AuthService failingService = new AuthService(
					socialAccountRepository, refreshTokenRepository, pendingSignupRepository,
					stubAccessTokenIssuer, tokenProperties(), spyUserRegistrar, failingStub, Clock.fixed(NOW, ZoneOffset.UTC));

			assertThatIllegalStateException().isThrownBy(() -> failingService.refresh(refreshToken));

			assertThat(refreshTokenRepository.saved()).singleElement()
					.satisfies(saved -> assertThat(saved.refreshToken().value()).isEqualTo(refreshToken));
		}

		@Test
		void 회원이_이미_없으면_거절한다() {
			socialAccountRepository.save(googleAccount(UUID.randomUUID(), "google-of-withdrawn-user"));

			assertSessionExpired(login("google-of-withdrawn-user"));
		}

		private void assertSessionExpired(String refreshToken) {
			assertThatExceptionOfType(BusinessException.class)
					.isThrownBy(() -> authService.refresh(refreshToken))
					.satisfies(e -> assertThat(e.getErrorCode()).isEqualTo(AuthErrorCode.SESSION_EXPIRED));
		}
	}

	@Nested
	@DisplayName("로그아웃하면")
	class WhenLoggingOut {

		@Test
		void 이_기기의_로그인만_끊고_다른_기기의_로그인은_남긴다() {
			String thisDevice = login("google-1");
			String otherDevice = login("google-1");

			authService.logout(thisDevice);

			assertThat(refreshTokenRepository.saved()).singleElement()
					.satisfies(saved -> assertThat(saved.refreshToken().value()).isEqualTo(otherDevice));
		}

		@ParameterizedTest
		@NullSource
		@ValueSource(strings = {"broken", "0b2f4c1e-8f0a-4a53-9d0e-0f4f0c1f2a3b.unknown"})
		void 쿠키가_없거나_모르는_토큰이어도_조용히_끝낸다(String refreshToken) {
			login("google-1");

			assertThatNoException().isThrownBy(() -> authService.logout(refreshToken));

			assertThat(refreshTokenRepository.saved()).hasSize(1);
		}
	}

	private String login(String sub) {
		return ((LoginResult.LoginCompleted) authService.login("google", sub)).refreshToken();
	}

	@Test
	void 지원하지_않는_제공자로_로그인하면_아무것도_저장하지_않고_거절한다() {
		assertThatIllegalArgumentException().isThrownBy(() -> authService.login("github", "google-1"))
				.withMessageContaining("github");

		assertThat(refreshTokenRepository.saved()).isEmpty();
		assertThat(pendingSignupRepository.saved()).isEmpty();
	}
}
