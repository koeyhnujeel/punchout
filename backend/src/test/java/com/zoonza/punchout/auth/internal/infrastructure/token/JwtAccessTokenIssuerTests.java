package com.zoonza.punchout.auth.internal.infrastructure.token;

import com.zoonza.punchout.auth.internal.application.TokenProperties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.UUID;

import static com.zoonza.punchout.auth.internal.fixture.TokenPropertiesFixture.*;
import static org.assertj.core.api.Assertions.*;

class JwtAccessTokenIssuerTests {

	private static final UUID USER_ID = UUID.randomUUID();

	private final JwtConfig jwtConfig = new JwtConfig();
	private final JwtDecoder jwtDecoder = jwtConfig.jwtDecoder(tokenProperties());

	@Test
	void 회원_ID와_역할을_담고_설정한_시간이_지나면_만료되는_토큰을_만든다() {
		Instant now = Instant.now().truncatedTo(ChronoUnit.SECONDS);

		Jwt jwt = jwtDecoder.decode(issueAt(now, tokenProperties()));

		assertThat(jwt.getSubject()).isEqualTo(USER_ID.toString());
		assertThat(jwt.getClaimAsString("role")).isEqualTo("ADMIN");
		assertThat(jwt.getIssuedAt()).isEqualTo(now);
		assertThat(jwt.getExpiresAt()).isEqualTo(now.plus(ACCESS_TOKEN_TTL));
	}

	@Test
	void 만료된_토큰은_받지_않는다() {
		String expired = issueAt(Instant.now().minus(ACCESS_TOKEN_TTL).minus(Duration.ofMinutes(5)), tokenProperties());

		assertThatExceptionOfType(JwtException.class).isThrownBy(() -> jwtDecoder.decode(expired))
				.withMessageContaining("expired");
	}

	@Test
	void 다른_키로_서명한_토큰은_받지_않는다() {
		String forged = issueAt(Instant.now(), withSecretKey(Base64.getEncoder().encodeToString(new byte[32])));

		assertThatExceptionOfType(JwtException.class).isThrownBy(() -> jwtDecoder.decode(forged))
				.withMessageContaining("Invalid signature");
	}

	@ParameterizedTest
	@NullSource
	@ValueSource(strings = {"", "c2hvcnQta2V5"})
	void 서명_키가_없거나_짧으면_앱이_켜지지_않는다(String secretKey) {
		assertThatIllegalStateException().isThrownBy(() -> jwtConfig.jwtDecoder(withSecretKey(secretKey)))
				.withMessageContaining("auth.token.secret-key");
	}

	private String issueAt(Instant now, TokenProperties properties) {
		return new JwtAccessTokenIssuer(Clock.fixed(now, ZoneOffset.UTC), jwtConfig.jwtEncoder(properties), properties)
				.issue(USER_ID, "ADMIN");
	}

	private static TokenProperties withSecretKey(String secretKey) {
		return new TokenProperties(secretKey, ACCESS_TOKEN_TTL, REFRESH_TOKEN_TTL);
	}
}
