package com.zoonza.punchout.auth.internal.presentation.dto;

import com.zoonza.punchout.auth.internal.application.dto.SignupCommand;
import jakarta.validation.constraints.NotNull;

import java.time.LocalTime;
import java.time.ZoneId;

public record SignupRequest(
        @NotNull LocalTime workStart,
        @NotNull LocalTime workEnd,
        @NotNull ZoneId timeZone,
        String city,
        String industry) {

    public SignupCommand toCommand(String signupKey) {
        return new SignupCommand(
                signupKey,
                workStart,
                workEnd,
                timeZone,
                city,
                industry);
    }
}
