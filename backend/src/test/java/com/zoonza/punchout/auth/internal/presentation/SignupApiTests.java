package com.zoonza.punchout.auth.internal.presentation;

import com.zoonza.punchout.auth.internal.application.dto.LoginResult;
import com.zoonza.punchout.auth.internal.application.port.in.AuthUseCase;
import com.zoonza.punchout.testcontainers.ApiTest;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.UUID;

import static com.zoonza.punchout.auth.internal.fixture.SignupCommandFixture.signupCommand;
import static com.zoonza.punchout.auth.internal.fixture.SignupCommandFixture.uniqueNickname;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ApiTest
class SignupApiTests {

	private static final String BODY_FORMAT = """
			{"workStart": "09:00", "workEnd": "17:30", "timeZone": "America/New_York",
			 "nickname": "%s", "city": "new_york_ny", "industry": "finance"}
			""";

	@Autowired
	MockMvc mockMvc;

	@Autowired
	AuthUseCase authUseCase;

	@Autowired
	JdbcTemplate jdbcTemplate;

	private final String sub = UUID.randomUUID().toString();
	private final String nickname = uniqueNickname();
	private final String requestBody = BODY_FORMAT.formatted(nickname);

	@Test
	void 가입하면_리프레시_토큰_쿠키를_받고_다음부터는_바로_로그인된다() throws Exception {
		mockMvc.perform(signup(requestBody).cookie(signupKeyCookie()))
				.andExpect(status().isOk())
				.andExpect(cookie().exists("refresh_token"))
				.andExpect(cookie().maxAge("signup_key", 0));

		assertThat(authUseCase.login("google", sub)).isInstanceOf(LoginResult.LoginCompleted.class);
	}

	@Test
	void 가입_화면에서_입력한_값이_뒤바뀌지_않고_그대로_저장된다() throws Exception {
		mockMvc.perform(signup(requestBody).cookie(signupKeyCookie())).andExpect(status().isOk());

		assertThat(jdbcTemplate.queryForObject("""
				SELECT CONCAT_WS('|', p.work_start, p.work_end, p.time_zone, p.nickname, p.city, p.industry)
				FROM social_accounts s
				JOIN users u ON u.id = s.user_id
				JOIN user_profiles p ON p.id = u.profile_id
				WHERE s.sub = ?
				""", String.class, sub)).isEqualTo("09:00:00|17:30:00|America/New_York|" + nickname + "|new_york_ny|finance");
	}

	@Test
	void 가입_키_쿠키가_없으면_다시_로그인하도록_401과_오류_코드로_답한다() throws Exception {
		mockMvc.perform(signup(requestBody))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("SIGNUP_EXPIRED"))
				.andExpect(cookie().doesNotExist("refresh_token"));
	}

	@ParameterizedTest
	@ValueSource(strings = {"workStart", "workEnd", "timeZone", "nickname"})
	void 필수_항목이_하나라도_빠지면_400으로_거절한다(String missingField) throws Exception {
		String body = requestBody.replace("\"" + missingField + "\"", "\"ignored\"");

		mockMvc.perform(signup(body).cookie(signupKeyCookie()))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("BAD_REQUEST"));
	}

	@ParameterizedTest
	@CsvSource({"new_york_ny, atlantis", "finance, piracy", "17:30, 09:00", "America/New_York, -05:00"})
	void 입력한_값이_잘못됐으면_500과_오류_코드로_거절한다(String valid, String invalid) throws Exception {
		mockMvc.perform(signup(requestBody.replace(valid, invalid)).cookie(signupKeyCookie()))
				.andExpect(status().isInternalServerError())
				.andExpect(jsonPath("$.code").value("INTERNAL_SERVER_ERROR"))
				.andExpect(cookie().doesNotExist("refresh_token"));
	}

	@Test
	void 닉네임이_규칙에_맞지_않으면_500과_오류_코드로_거절한다() throws Exception {
		mockMvc.perform(signup(BODY_FORMAT.formatted("has space")).cookie(signupKeyCookie()))
				.andExpect(status().isInternalServerError())
				.andExpect(jsonPath("$.code").value("INTERNAL_SERVER_ERROR"))
				.andExpect(cookie().doesNotExist("refresh_token"));
	}

	@Test
	void 다른_기기에서_먼저_가입한_계정이면_409와_오류_코드로_답한다() throws Exception {
		Cookie otherDeviceCookie = signupKeyCookie();
		Cookie thisDeviceCookie = signupKeyCookie();
		mockMvc.perform(signup(requestBody).cookie(otherDeviceCookie)).andExpect(status().isOk());

		mockMvc.perform(signup(requestBody).cookie(thisDeviceCookie))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.code").value("ALREADY_SIGNED_UP"))
				.andExpect(cookie().doesNotExist("refresh_token"));
	}

	@Test
	void 구글_계정_연결에_실패하면_만들던_회원도_남기지_않는다() {
		String tooLongSub = "1".repeat(1000);
		String signupKey = ((LoginResult.SignupRequired) authUseCase.login("google", tooLongSub)).signupKey();
		int usersBefore = countUsers();

		assertThatThrownBy(() -> authUseCase.signup(signupCommand(signupKey)))
				.hasStackTraceContaining("Data too long for column 'sub'");

		assertThat(countUsers()).isEqualTo(usersBefore);
	}

	private int countUsers() {
		return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM users", Integer.class);
	}

	private Cookie signupKeyCookie() {
		return new Cookie("signup_key", signupKey());
	}

	private String signupKey() {
		return ((LoginResult.SignupRequired) authUseCase.login("google", sub)).signupKey();
	}

	private static MockHttpServletRequestBuilder signup(String body) {
		return post("/api/auth/signup").contentType(MediaType.APPLICATION_JSON).content(body);
	}
}
