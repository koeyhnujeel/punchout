package com.zoonza.punchout.auth.internal.presentation.dto;

import com.zoonza.punchout.auth.internal.application.dto.SignupCommand;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalTime;
import java.time.ZoneId;

public record SignupRequest(
        @NotNull(message = "출근 시각은 비어 있을 수 없습니다")
        LocalTime workStart,

        @NotNull(message = "퇴근 시각은 비어 있을 수 없습니다")
        LocalTime workEnd,

        @NotNull(message = "시간대는 비어 있을 수 없습니다")
        ZoneId timeZone,

        @NotBlank(message = "닉네임은 비어 있을 수 없습니다")
        @Size(min = 3, max = 24, message = "닉네임은 {min}~{max}자여야 합니다")
        @Pattern(regexp = "[A-Za-z0-9_.]*", message = "닉네임은 영문, 숫자, 밑줄, 마침표만 사용할 수 있습니다")
        String nickname,

        String city,

        String industry) {

    @AssertTrue(message = "출근 시각과 퇴근 시각은 같을 수 없습니다")
    public boolean isWorkTimeDistinct() {
        return workStart == null || !workStart.equals(workEnd);
    }

    @AssertTrue(message = "지역 시간대여야 합니다")
    public boolean isRegionalTimeZone() {
        return timeZone == null || ZoneId.getAvailableZoneIds().contains(timeZone.getId());
    }

    public SignupCommand toCommand(String signupKey) {
        return new SignupCommand(
                signupKey,
                workStart,
                workEnd,
                timeZone,
                nickname,
                city,
                industry);
    }
}
