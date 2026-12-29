package com.zoonza.punchout.user.internal.presentation.rest;

import com.zoonza.punchout.testcontainers.ApiTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ApiTest
class SuggestNicknameApiTests {

	@Autowired
	MockMvc mockMvc;

	@Test
	void 아직_가입하지_않은_사람도_닉네임을_제안받을_수_있다() throws Exception {
		mockMvc.perform(get("/api/users/nicknames/suggestion"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nickname").value(matchesPattern("([A-Z][a-z]+){2}[0-9]{4}")));
	}
}
