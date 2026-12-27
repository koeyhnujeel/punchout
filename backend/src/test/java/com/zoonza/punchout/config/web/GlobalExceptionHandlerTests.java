package com.zoonza.punchout.config.web;

import com.zoonza.punchout.common.error.BusinessException;
import com.zoonza.punchout.common.error.ErrorCode;
import com.zoonza.punchout.common.error.ErrorType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GlobalExceptionHandlerTests {

	private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new StubController())
			.setControllerAdvice(new GlobalExceptionHandler())
			.build();

	@ParameterizedTest
	@CsvSource({"INVALID_INPUT, 400", "UNAUTHORIZED, 401", "NOT_FOUND, 404", "CONFLICT, 409"})
	void 오류_종류에_맞는_상태_코드와_오류_코드로_답한다(ErrorType type, int expectedStatus) throws Exception {
		mockMvc.perform(get("/fail").param("type", type.name()))
				.andExpect(status().is(expectedStatus))
				.andExpect(jsonPath("$.code").value("TEST_ERROR"))
				.andExpect(jsonPath("$.detail").value("테스트 오류"));
	}

	@Test
	void 예상하지_못한_오류는_내용을_드러내지_않고_500으로_답한다() throws Exception {
		mockMvc.perform(get("/bug"))
				.andExpect(status().isInternalServerError())
				.andExpect(jsonPath("$.code").value("INTERNAL_SERVER_ERROR"))
				.andExpect(content().string(not(containsString("내부 사정"))));
	}

	@Test
	void 권한이_없으면_403으로_답한다() throws Exception {
		mockMvc.perform(get("/forbidden"))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.code").value("FORBIDDEN"));
	}

	@Test
	void Spring이_먼저_거절한_요청에도_오류_코드를_담는다() throws Exception {
		mockMvc.perform(get("/fail").param("type", "NO_SUCH_TYPE"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("BAD_REQUEST"));
		mockMvc.perform(post("/fail"))
				.andExpect(status().isMethodNotAllowed())
				.andExpect(jsonPath("$.code").value("METHOD_NOT_ALLOWED"));
	}

	/** Stub: 주소마다 정해 둔 오류를 항상 던진다. */
	@RestController
	static class StubController {

		@GetMapping("/fail")
		void fail(@RequestParam("type") ErrorType type) {
			throw new BusinessException(new TestErrorCode("TEST_ERROR", type, "테스트 오류"));
		}

		@GetMapping("/bug")
		void bug() {
			throw new IllegalStateException("내부 사정");
		}

		@GetMapping("/forbidden")
		void forbidden() {
			throw new AccessDeniedException("관리자만 쓸 수 있습니다");
		}
	}

	record TestErrorCode(String name, ErrorType type, String message) implements ErrorCode {
	}
}
