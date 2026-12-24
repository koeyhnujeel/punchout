package com.zoonza.punchout.auth.internal.presentation.oauth2;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class OAuth2LoginFailureHandlerTests {

	/** Dummy: 핸들러가 받기만 하고 쓰지 않는다. */
	private final MockHttpServletRequest dummyRequest = new MockHttpServletRequest();
	private final MockHttpServletResponse response = new MockHttpServletResponse();

	private final OAuth2LoginFailureHandler handler = new OAuth2LoginFailureHandler();

	static Stream<AuthenticationException> 취소가_아닌_실패() {
		return Stream.of(
				new OAuth2AuthenticationException("invalid_token_response"),
				new AuthenticationServiceException("access_denied"));
	}

	@Test
	void 사용자가_로그인을_취소하면_오류_표시_없이_메인으로_돌려보낸다() throws Exception {
		handler.onAuthenticationFailure(dummyRequest, response, new OAuth2AuthenticationException("access_denied"));

		assertThat(response.getRedirectedUrl()).isEqualTo("/");
	}

	@ParameterizedTest
	@MethodSource("취소가_아닌_실패")
	void 취소가_아닌_이유로_실패하면_오류를_알리며_메인으로_돌려보낸다(AuthenticationException exception) throws Exception {
		handler.onAuthenticationFailure(dummyRequest, response, exception);

		assertThat(response.getRedirectedUrl()).isEqualTo("/?error=login_failed");
	}
}
