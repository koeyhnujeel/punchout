package com.zoonza.punchout.auth.internal.presentation;

import com.jayway.jsonpath.JsonPath;
import com.zoonza.punchout.auth.internal.application.dto.LoginResult;
import com.zoonza.punchout.auth.internal.application.dto.SignupCommand;
import com.zoonza.punchout.auth.internal.application.port.in.AuthUseCase;
import com.zoonza.punchout.testcontainers.ApiTest;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static com.zoonza.punchout.auth.internal.fixture.SignupCommandFixture.signupCommand;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ApiTest
class RefreshApiTests {

	@Autowired
	MockMvc mockMvc;

	@Autowired
	AuthUseCase authUseCase;

	private SignupCommand signupCommand;
	private Cookie refreshCookie;

	@BeforeEach
	void 가입해서_리프레시_토큰을_받는다() {
		var login = (LoginResult.SignupRequired) authUseCase.login("google", UUID.randomUUID().toString());
		signupCommand = signupCommand(login.signupKey());
		refreshCookie = new Cookie("refresh_token", authUseCase.signup(signupCommand));
	}

	@Test
	void 화면에_필요한_회원_정보와_함께_새_토큰을_준다() throws Exception {
		mockMvc.perform(post("/api/auth/refresh").cookie(refreshCookie))
				.andExpect(status().isOk())
				.andExpect(cookie().exists("refresh_token"))
				.andExpect(jsonPath("$.accessToken").isNotEmpty())
				.andExpect(jsonPath("$.refreshToken").doesNotExist())
				.andExpect(jsonPath("$.user.nickname").value(signupCommand.nickname()))
				.andExpect(jsonPath("$.user.workStart").value("09:00"))
				.andExpect(jsonPath("$.user.workEnd").value("17:30"))
				.andExpect(jsonPath("$.user.timeZone").value("America/New_York"));
	}

	@Test
	void 새로_받은_쿠키로_다시_재발급할_수_있다() throws Exception {
		Cookie rotated = refresh().getCookie("refresh_token");

		assertThat(rotated.getValue()).isNotEqualTo(refreshCookie.getValue());
		mockMvc.perform(post("/api/auth/refresh").cookie(rotated)).andExpect(status().isOk());
	}

	/** 아직 회원 API가 없어, 없는 주소가 401이 아니라 404로 답하면 인증을 통과한 것으로 본다. */
	@Test
	void 받은_액세스_토큰으로_일반_회원_권한을_얻어_회원_API에_들어갈_수_있다() throws Exception {
		String accessToken = JsonPath.read(refresh().getContentAsString(), "$.accessToken");

		mockMvc.perform(get("/api/no-such-api").header("Authorization", "Bearer " + accessToken))
				.andExpect(status().isNotFound())
				.andExpect(authenticated().withAuthentication(authentication ->
						assertThat(authentication.getAuthorities())
								.extracting(GrantedAuthority::getAuthority)
								.contains("ROLE_MEMBER")
								.doesNotContain("ROLE_ADMIN")));
	}

	@Test
	void 서명을_고친_액세스_토큰으로는_회원_API에_들어갈_수_없다() throws Exception {
		String accessToken = JsonPath.read(refresh().getContentAsString(), "$.accessToken");

		mockMvc.perform(get("/api/no-such-api").header("Authorization", "Bearer " + accessToken + "x"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void 쿠키가_없으면_로그인하지_않은_것으로_보고_401과_오류_코드로_답한다() throws Exception {
		mockMvc.perform(post("/api/auth/refresh"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("SESSION_EXPIRED"));
	}

	private MockHttpServletResponse refresh() throws Exception {
		return mockMvc.perform(post("/api/auth/refresh").cookie(refreshCookie)).andReturn().getResponse();
	}
}
