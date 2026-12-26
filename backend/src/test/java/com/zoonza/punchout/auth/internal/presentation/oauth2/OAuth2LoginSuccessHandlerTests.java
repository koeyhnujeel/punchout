package com.zoonza.punchout.auth.internal.presentation.oauth2;

import com.zoonza.punchout.auth.internal.application.dto.LoginResult;
import com.zoonza.punchout.auth.internal.application.port.in.AuthUseCase;
import com.zoonza.punchout.auth.internal.presentation.AuthCookieFactory;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static com.zoonza.punchout.auth.internal.fixture.OAuth2LoginFixture.googleLogin;
import static com.zoonza.punchout.auth.internal.fixture.TokenPropertiesFixture.tokenProperties;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.mock;

class OAuth2LoginSuccessHandlerTests {

	/** Dummy: 핸들러가 받기만 하고 쓰지 않는다. */
	private final MockHttpServletRequest dummyRequest = new MockHttpServletRequest();
	private final MockHttpServletResponse response = new MockHttpServletResponse();

	@Test
	void 이미_가입한_회원에게는_리프레시_토큰_쿠키만_주고_메인으로_보낸다() throws Exception {
		AuthUseCase stubAuthUseCase = new StubAuthUseCase(new LoginResult.LoginCompleted("family.secret"));

		handlerWith(stubAuthUseCase).onAuthenticationSuccess(dummyRequest, response, googleLogin("google-1"));

		assertThat(response.getCookies()).singleElement().satisfies(cookie -> {
			assertThat(cookie.getName()).isEqualTo("refresh_token");
			assertThat(cookie.getValue()).isEqualTo("family.secret");
		});
		assertThat(response.getRedirectedUrl()).isEqualTo("/");
	}

	@Test
	void 처음_로그인한_사람에게는_가입_키_쿠키만_주고_가입_화면으로_보낸다() throws Exception {
		AuthUseCase stubAuthUseCase = new StubAuthUseCase(new LoginResult.SignupRequired("signup-key"));

		handlerWith(stubAuthUseCase).onAuthenticationSuccess(dummyRequest, response, googleLogin("google-1"));

		assertThat(response.getCookies()).singleElement().satisfies(cookie -> {
			assertThat(cookie.getName()).isEqualTo("signup_key");
			assertThat(cookie.getValue()).isEqualTo("signup-key");
		});
		assertThat(response.getRedirectedUrl()).isEqualTo("/signup");
	}

	/** 유스케이스에 무엇을 넘기는지가 확인할 내용이라 Mock으로 호출을 검증한다. */
	@Test
	void 구글이_확인해_준_sub로_로그인을_요청한다() throws Exception {
		AuthUseCase mockAuthUseCase = mock();
		given(mockAuthUseCase.login("google", "google-1")).willReturn(new LoginResult.SignupRequired("signup-key"));

		handlerWith(mockAuthUseCase).onAuthenticationSuccess(dummyRequest, response, googleLogin("google-1"));

		then(mockAuthUseCase).should().login("google", "google-1");
	}

	private static OAuth2LoginSuccessHandler handlerWith(AuthUseCase authUseCase) {
		return new OAuth2LoginSuccessHandler(authUseCase, new AuthCookieFactory(tokenProperties()));
	}
}
