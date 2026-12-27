package com.zoonza.punchout.config.web;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class LoginErrorViewResolverTests {

	private final LoginErrorViewResolver resolver = new LoginErrorViewResolver();

	@ParameterizedTest
	@ValueSource(strings = {"/oauth2/authorization/google", "/login/oauth2/code/google"})
	void 로그인하다_서버_오류가_나면_오류를_알리며_메인으로_보낸다(String path) {
		ModelAndView view = resolve(path, HttpStatus.INTERNAL_SERVER_ERROR);

		assertThat(view.getViewName()).isEqualTo("redirect:/?error=login_failed");
	}

	@Test
	void 오류의_자세한_내용을_주소에_붙이지_않는다() {
		assertThat(resolve("/oauth2/authorization/google", HttpStatus.INTERNAL_SERVER_ERROR).getModel()).isEmpty();
	}

	@ParameterizedTest
	@CsvSource({"/api/auth/refresh, INTERNAL_SERVER_ERROR", "/oauth2/authorization/unknown, NOT_FOUND"})
	void 로그인_중_난_서버_오류가_아니면_관여하지_않는다(String path, HttpStatus status) {
		assertThat(resolve(path, status)).isNull();
	}

	private ModelAndView resolve(String path, HttpStatus status) {
		return resolver.resolveErrorView(new MockHttpServletRequest(), status, Map.of("path", path));
	}
}
