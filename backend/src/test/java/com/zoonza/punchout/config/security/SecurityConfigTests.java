package com.zoonza.punchout.config.security;

import com.zoonza.punchout.testcontainers.ApiTest;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ApiTest
class SecurityConfigTests {

	@Autowired
	MockMvc mockMvc;

	@Test
	void 로그인하지_않고_회원_API를_부르면_로그인_화면으로_보내지_않고_401로_답한다() throws Exception {
		mockMvc.perform(get("/api/settings"))
				.andExpect(status().isUnauthorized())
				.andExpect(redirectedUrl(null))
				.andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
	}

	@Test
	void 쓸_수_없는_액세스_토큰이면_오류_코드와_함께_401로_답한다() throws Exception {
		mockMvc.perform(get("/api/settings").header("Authorization", "Bearer broken"))
				.andExpect(status().isUnauthorized())
				.andExpect(header().string("WWW-Authenticate", startsWith("Bearer error=\"invalid_token\"")))
				.andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
	}

	/** 아직 권한을 따지는 API가 없어 핸들러를 직접 부른다. */
	@Test
	void 권한이_없으면_오류_코드와_함께_403으로_답한다(@Autowired SecurityExceptionHandler handler) throws Exception {
		MockHttpServletResponse response = new MockHttpServletResponse();

		handler.handle(new MockHttpServletRequest("GET", "/api/settings"), response, new AccessDeniedException("거절"));

		assertThat(response.getStatus()).isEqualTo(403);
		assertThat(response.getContentType()).startsWith("application/problem+json");
		assertThat(response.getContentAsString()).contains("\"code\":\"FORBIDDEN\"", "권한이 없습니다")
				.doesNotContain("\"properties\"");
	}

	@Nested
	@DisplayName("구글 로그인을 시작하면")
	class WhenGoogleLoginStarts {

		private MockHttpServletResponse response;
		private Cookie stateCookie;

		@BeforeEach
		void 구글_로그인_주소를_연다() throws Exception {
			response = mockMvc.perform(get("/oauth2/authorization/google")).andReturn().getResponse();
			stateCookie = response.getCookie("oauth2_state");
		}

		@Test
		void openid만_요청하며_구글로_보낸다() {
			assertThat(response.getRedirectedUrl())
					.startsWith("https://accounts.google.com/")
					.contains("&scope=openid&", "nonce=", "code_challenge_method=S256");
		}

		@Test
		void 구글에서_취소하고_돌아오면_오류_표시_없이_메인으로_보낸다() throws Exception {
			mockMvc.perform(get("/login/oauth2/code/google")
							.param("error", "access_denied")
							.param("state", stateCookie.getValue())
							.cookie(stateCookie))
					.andExpect(redirectedUrl("/"));
		}

		/** 취소 응답을 쓰면, 요청을 찾아냈을 때는 "/"로 가므로 브라우저 확인에서 막힌 것과 구분된다. */
		@Test
		void 로그인을_시작하지_않은_브라우저로_돌아오면_저장된_요청을_찾지_못해_실패한다() throws Exception {
			mockMvc.perform(get("/login/oauth2/code/google")
							.param("error", "access_denied")
							.param("state", stateCookie.getValue()))
					.andExpect(redirectedUrl("/?error=login_failed"));
		}
	}
}
