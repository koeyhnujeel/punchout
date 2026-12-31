package com.zoonza.punchout.auth.internal.presentation.oauth2;

import com.zoonza.punchout.auth.internal.application.dto.LoginResult;
import com.zoonza.punchout.auth.internal.application.port.in.AuthUseCase;
import com.zoonza.punchout.auth.internal.presentation.AuthCookieFactory;
import org.junit.jupiter.api.AfterEach;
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
	/** Mock: 구글이 확인해 준 sub로 물었을 때만 정해 둔 결과를 돌려주고, 무엇을 몇 번 불렀는지도 확인한다. */
	private final AuthUseCase authUseCase = mock();
	private final OAuth2LoginSuccessHandler handler =
			new OAuth2LoginSuccessHandler(authUseCase, new AuthCookieFactory(tokenProperties()));

	/** 부를 때마다 토큰이나 가입 키가 저장되므로 두 번 부르면 안 된다. */
	@AfterEach
	void 로그인은_한_번만_요청해야_한다() {
		then(authUseCase).should().login("google", "google-1");
		then(authUseCase).shouldHaveNoMoreInteractions();
	}

	@Test
	void 이미_가입한_회원에게는_리프레시_토큰_쿠키만_주고_메인으로_보낸다() throws Exception {
		given(authUseCase.login("google", "google-1")).willReturn(new LoginResult.LoginCompleted("family.secret"));

		handler.onAuthenticationSuccess(dummyRequest, response, googleLogin("google-1"));

		assertThat(response.getCookies()).singleElement().satisfies(cookie -> {
			assertThat(cookie.getName()).isEqualTo("refresh_token");
			assertThat(cookie.getValue()).isEqualTo("family.secret");
		});
		assertThat(response.getRedirectedUrl()).isEqualTo("/");
	}

	@Test
	void 처음_로그인한_사람에게는_가입_키_쿠키만_주고_가입_화면으로_보낸다() throws Exception {
		given(authUseCase.login("google", "google-1")).willReturn(new LoginResult.SignupRequired("signup-key"));

		handler.onAuthenticationSuccess(dummyRequest, response, googleLogin("google-1"));

		assertThat(response.getCookies()).singleElement().satisfies(cookie -> {
			assertThat(cookie.getName()).isEqualTo("signup_key");
			assertThat(cookie.getValue()).isEqualTo("signup-key");
		});
		assertThat(response.getRedirectedUrl()).isEqualTo("/signup");
	}
}
