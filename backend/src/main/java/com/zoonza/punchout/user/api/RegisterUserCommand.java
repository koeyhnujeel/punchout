package com.zoonza.punchout.user.api;

import java.time.LocalTime;
import java.time.ZoneId;

public record RegisterUserCommand(
        LocalTime workStart,
        LocalTime workEnd,
        ZoneId timeZone,
        String nickname,
        String city,
        String industry) {
}
