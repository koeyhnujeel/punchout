package com.zoonza.punchout.auth.internal.application.dto;


import java.time.LocalTime;
import java.time.ZoneId;

public record SignupCommand(
        String signupKey,
        LocalTime workStart,
        LocalTime workEnd,
        ZoneId timeZone,
        String nickname,
        String city,
        String industry) {
}
