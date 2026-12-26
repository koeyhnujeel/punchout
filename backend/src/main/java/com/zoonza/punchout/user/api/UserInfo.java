package com.zoonza.punchout.user.api;

import java.time.LocalTime;
import java.time.ZoneId;

public record UserInfo(
        String role,
        String nickname,
        LocalTime workStart,
        LocalTime workEnd,
        ZoneId timeZone) {
}
