package com.zoonza.punchout.auth.internal.presentation.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.zoonza.punchout.auth.internal.application.dto.RefreshResult;
import com.zoonza.punchout.user.api.UserInfo;

import java.time.LocalTime;
import java.time.ZoneId;

public record RefreshResponse(String accessToken, User user) {

    public static RefreshResponse from(RefreshResult result) {
        return new RefreshResponse(result.accessToken(), User.from(result.user()));
    }

    public record User(
            String nickname,
            @JsonFormat(pattern = "HH:mm") LocalTime workStart,
            @JsonFormat(pattern = "HH:mm") LocalTime workEnd,
            ZoneId timeZone) {

        private static User from(UserInfo user) {
            return new User(
                    user.nickname(),
                    user.workStart(),
                    user.workEnd(),
                    user.timeZone());
        }
    }
}
