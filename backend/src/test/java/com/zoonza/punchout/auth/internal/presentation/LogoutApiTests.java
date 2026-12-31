package com.zoonza.punchout.auth.internal.presentation;

import com.zoonza.punchout.auth.internal.application.dto.LoginResult;
import com.zoonza.punchout.auth.internal.application.port.in.AuthUseCase;
import com.zoonza.punchout.testcontainers.ApiTest;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static com.zoonza.punchout.auth.internal.fixture.SignupCommandFixture.signupCommand;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ApiTest
class LogoutApiTests {

	@Autowired
	MockMvc mockMvc;

	@Autowired
	AuthUseCase authUseCase;

	/** 액세스 토큰이 만료된 뒤에도 로그아웃할 수 있어야 해서 Authorization 헤더 없이 부른다. */
	@Test
	void 로그아웃하면_쿠키를_지우고_그_토큰으로는_더_재발급하지_않는다() throws Exception {
		var login = (LoginResult.SignupRequired) authUseCase.login("google", UUID.randomUUID().toString());
		Cookie refreshCookie = new Cookie("refresh_token", authUseCase.signup(signupCommand(login.signupKey())));

		mockMvc.perform(post("/api/auth/logout").cookie(refreshCookie))
				.andExpect(status().isNoContent())
				.andExpect(cookie().value("refresh_token", ""))
				.andExpect(cookie().maxAge("refresh_token", 0))
				.andExpect(cookie().path("refresh_token", "/"));

		mockMvc.perform(post("/api/auth/refresh").cookie(refreshCookie)).andExpect(status().isUnauthorized());
	}

	@Test
	void 쿠키_없이_로그아웃해도_성공으로_답한다() throws Exception {
		mockMvc.perform(post("/api/auth/logout")).andExpect(status().isNoContent());
	}
}
