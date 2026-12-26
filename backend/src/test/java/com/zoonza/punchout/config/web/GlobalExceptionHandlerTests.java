package com.zoonza.punchout.config.web;

import com.zoonza.punchout.common.error.BusinessException;
import com.zoonza.punchout.common.error.ErrorCode;
import com.zoonza.punchout.common.error.ErrorType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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

	/** Stub: 요청받은 종류의 오류를 항상 던진다. */
	@RestController
	static class StubController {

		@GetMapping("/fail")
		void fail(@RequestParam("type") ErrorType type) {
			throw new BusinessException(new TestErrorCode("TEST_ERROR", type, "테스트 오류"));
		}
	}

	record TestErrorCode(String name, ErrorType type, String message) implements ErrorCode {
	}
}
