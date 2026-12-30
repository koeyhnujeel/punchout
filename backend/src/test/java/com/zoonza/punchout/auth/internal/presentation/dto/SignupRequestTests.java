package com.zoonza.punchout.auth.internal.presentation.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/** 허용하는 값과 거절하는 값은 user 모듈의 NicknameTests, WorkScheduleTests와 맞춘다. */
class SignupRequestTests {

	private static final LocalTime WORK_START = LocalTime.of(9, 0);
	private static final LocalTime WORK_END = LocalTime.of(17, 30);
	private static final ZoneId NEW_YORK = ZoneId.of("America/New_York");

	private static ValidatorFactory validatorFactory;
	private static Validator validator;

	@BeforeAll
	static void 검증기를_준비한다() {
		validatorFactory = Validation.buildDefaultValidatorFactory();
		validator = validatorFactory.getValidator();
	}

	@AfterAll
	static void 검증기를_닫는다() {
		validatorFactory.close();
	}

	@ParameterizedTest
	@ValueSource(strings = {"abc", "jake.exe", "Inmate_42", "...", "abcdefghijklmnopqrstuvwx"})
	void 영문과_숫자와_밑줄과_마침표로_3자에서_24자까지의_닉네임을_받는다(String nickname) {
		assertThat(invalidFields(withNickname(nickname))).isEmpty();
	}

	@ParameterizedTest
	@NullSource
	@ValueSource(strings = {"", "   ", "ab", "abcdefghijklmnopqrstuvwxy", "has space", " jake", "닉네임입니다", "jake-exe",
			"jake.exe\n"})
	void 규칙에_맞지_않는_닉네임은_거절한다(String nickname) {
		assertThat(invalidFields(withNickname(nickname))).containsExactly("nickname");
	}

	@Test
	void 출근과_퇴근_시각이_같으면_거절한다() {
		assertThat(invalidFields(withWorkTime(WORK_START, WORK_START))).containsExactly("workTimeDistinct");
	}

	@Test
	void 퇴근이_출근보다_이른_야간_근무는_받는다() {
		assertThat(invalidFields(withWorkTime(LocalTime.of(22, 0), LocalTime.of(6, 0)))).isEmpty();
	}

	@Test
	void 출근이나_퇴근_시각이_없으면_빠진_항목만_알린다() {
		assertThat(invalidFields(withWorkTime(null, WORK_END))).containsExactly("workStart");
		assertThat(invalidFields(withWorkTime(WORK_START, null))).containsExactly("workEnd");
		assertThat(invalidFields(withWorkTime(null, null))).containsExactlyInAnyOrder("workStart", "workEnd");
	}

	@ParameterizedTest
	@ValueSource(strings = {"America/New_York", "America/Phoenix", "Asia/Seoul", "UTC"})
	void 지역_시간대를_받는다(ZoneId timeZone) {
		assertThat(invalidFields(withTimeZone(timeZone))).isEmpty();
	}

	@ParameterizedTest
	@ValueSource(strings = {"-05:00", "Z", "UTC+9", "GMT-5"})
	void 고정_시차는_거절한다(ZoneId timeZone) {
		assertThat(invalidFields(withTimeZone(timeZone))).containsExactly("regionalTimeZone");
	}

	@Test
	void 시간대가_없으면_거절한다() {
		assertThat(invalidFields(withTimeZone(null))).containsExactly("timeZone");
	}

	@Test
	void 도시와_업계는_고르지_않아도_된다() {
		assertThat(invalidFields(new SignupRequest(WORK_START, WORK_END, NEW_YORK, "jake.exe", null, null))).isEmpty();
	}

	private static SignupRequest withNickname(String nickname) {
		return new SignupRequest(WORK_START, WORK_END, NEW_YORK, nickname, "new_york_ny", "finance");
	}

	private static SignupRequest withWorkTime(LocalTime workStart, LocalTime workEnd) {
		return new SignupRequest(workStart, workEnd, NEW_YORK, "jake.exe", "new_york_ny", "finance");
	}

	private static SignupRequest withTimeZone(ZoneId timeZone) {
		return new SignupRequest(WORK_START, WORK_END, timeZone, "jake.exe", "new_york_ny", "finance");
	}

	private static Set<String> invalidFields(SignupRequest request) {
		return validator.validate(request).stream()
				.map(ConstraintViolation::getPropertyPath)
				.map(Object::toString)
				.collect(Collectors.toSet());
	}
}
