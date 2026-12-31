package com.zoonza.punchout.auth.internal.presentation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.http.ResponseCookie;

import java.time.Duration;
import java.util.stream.Stream;

import static com.zoonza.punchout.auth.internal.fixture.TokenPropertiesFixture.REFRESH_TOKEN_TTL;
import static com.zoonza.punchout.auth.internal.fixture.TokenPropertiesFixture.tokenProperties;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class AuthCookieFactoryTests {

	private static final AuthCookieFactory COOKIE_FACTORY = new AuthCookieFactory(tokenProperties());

	static Stream<ResponseCookie> 모든_인증_쿠키() {
		return Stream.of(
				COOKIE_FACTORY.refreshToken("token"),
				COOKIE_FACTORY.signupKey("key"),
				COOKIE_FACTORY.expiredRefreshToken(),
				COOKIE_FACTORY.expiredSignupKey());
	}

	@ParameterizedTest
	@MethodSource("모든_인증_쿠키")
	void 모든_인증_쿠키는_스크립트와_다른_사이트가_쓸_수_없게_만든다(ResponseCookie cookie) {
		assertThat(cookie.isHttpOnly()).isTrue();
		assertThat(cookie.isSecure()).isTrue();
		assertThat(cookie.getSameSite()).isEqualTo("Strict");
		assertThat(cookie.getPath()).isEqualTo("/");
	}

	@Test
	void 리프레시_토큰_쿠키는_토큰의_유효_기간만큼_유지된다() {
		ResponseCookie cookie = COOKIE_FACTORY.refreshToken("token");

		assertThat(cookie.getName()).isEqualTo("refresh_token");
		assertThat(cookie.getValue()).isEqualTo("token");
		assertThat(cookie.getMaxAge()).isEqualTo(REFRESH_TOKEN_TTL);
	}

	@Test
	void 가입_키_쿠키는_브라우저를_닫으면_사라진다() {
		ResponseCookie cookie = COOKIE_FACTORY.signupKey("key");

		assertThat(cookie.getName()).isEqualTo("signup_key");
		assertThat(cookie.getValue()).isEqualTo("key");
		assertThat(cookie.toString()).doesNotContain("Max-Age", "Expires");
	}

	static Stream<Arguments> 만료_쿠키() {
		return Stream.of(
				arguments("refresh_token", COOKIE_FACTORY.expiredRefreshToken()),
				arguments("signup_key", COOKIE_FACTORY.expiredSignupKey()));
	}

	@ParameterizedTest
	@MethodSource("만료_쿠키")
	void 만료_쿠키는_이름이_같은_쿠키를_비우고_바로_지운다(String name, ResponseCookie cookie) {
		assertThat(cookie.getName()).isEqualTo(name);
		assertThat(cookie.getValue()).isEmpty();
		assertThat(cookie.getMaxAge()).isEqualTo(Duration.ZERO);
	}
}
