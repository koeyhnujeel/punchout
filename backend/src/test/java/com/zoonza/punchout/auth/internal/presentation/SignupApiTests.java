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
		Cookie refreshCookie = mockMvc.perform(signup(requestBody).cookie(signupKeyCookie()))
				.andExpect(status().isOk())
				.andExpect(cookie().exists("refresh_token"))
				.andExpect(cookie().maxAge("signup_key", 0))
				.andReturn().getResponse().getCookie("refresh_token");

		mockMvc.perform(post("/api/auth/refresh").cookie(refreshCookie)).andExpect(status().isOk());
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
		String body = requestBodyWith("\"" + missingField + "\"", "\"ignored\"");

		mockMvc.perform(signup(body).cookie(signupKeyCookie()))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("BAD_REQUEST"));
	}

	@ParameterizedTest
	@CsvSource({"17:30, 09:00", "America/New_York, -05:00", "America/New_York, Mars/Base"})
	void 입력한_값이_규칙에_맞지_않으면_400으로_거절한다(String valid, String invalid) throws Exception {
		mockMvc.perform(signup(requestBodyWith(valid, invalid)).cookie(signupKeyCookie()))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("BAD_REQUEST"))
				.andExpect(cookie().doesNotExist("refresh_token"));
	}

	/** 화면에서는 목록에서만 고를 수 있어, 없는 값이 오면 양쪽 목록이 어긋난 서버 오류로 본다. */
	@ParameterizedTest
	@CsvSource({"new_york_ny, atlantis", "finance, piracy"})
	void 목록에_없는_도시나_업계면_500으로_거절한다(String valid, String invalid) throws Exception {
		mockMvc.perform(signup(requestBodyWith(valid, invalid)).cookie(signupKeyCookie()))
				.andExpect(status().isInternalServerError())
				.andExpect(jsonPath("$.code").value("INTERNAL_SERVER_ERROR"))
				.andExpect(cookie().doesNotExist("refresh_token"));
	}

	@ParameterizedTest
	@ValueSource(strings = {"", "ab", "abcdefghijklmnopqrstuvwxy", "has space", "jake-exe", "닉네임입니다"})
	void 닉네임이_규칙에_맞지_않으면_400으로_거절한다(String invalid) throws Exception {
		mockMvc.perform(signup(BODY_FORMAT.formatted(invalid)).cookie(signupKeyCookie()))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("BAD_REQUEST"))
				.andExpect(cookie().doesNotExist("refresh_token"));
	}

	@Test
	void 요청_검사에_실패하면_화면에_보여줄_수_있게_틀린_항목과_이유를_알려준다() throws Exception {
		mockMvc.perform(signup(BODY_FORMAT.formatted("ab")).cookie(signupKeyCookie()))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("BAD_REQUEST"))
				.andExpect(jsonPath("$.errors.length()").value(1))
				.andExpect(jsonPath("$.errors[0].field").value("nickname"))
				.andExpect(jsonPath("$.errors[0].message").value("닉네임은 3~24자여야 합니다"))
				.andExpect(cookie().doesNotExist("refresh_token"));
	}

	/** 요청 검사를 통과한 값이 도메인에서 막히면 500이 되므로, 두 규칙이 어긋나면 이 테스트가 실패한다. */
	@ParameterizedTest
	@ValueSource(strings = {"abc", "...", "___", "Jake_42.exe", "abcdefghijklmnopqrstuvwx"})
	void 요청에서_허용한_닉네임은_도메인에서도_받아_가입된다(String nickname) throws Exception {
		mockMvc.perform(signup(BODY_FORMAT.formatted(nickname)).cookie(signupKeyCookie()))
				.andExpect(status().isOk());
	}

	@ParameterizedTest
	@CsvSource({"17:30, 09:01", "17:30, 06:00", "America/New_York, America/Phoenix", "America/New_York, UTC"})
	void 요청에서_허용한_근무_시각과_시간대는_도메인에서도_받아_가입된다(String original, String allowed) throws Exception {
		mockMvc.perform(signup(requestBodyWith(original, allowed)).cookie(signupKeyCookie()))
				.andExpect(status().isOk());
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

	private String requestBodyWith(String original, String replacement) {
		assertThat(requestBody).contains(original);
		return requestBody.replace(original, replacement);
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
