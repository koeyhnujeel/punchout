package com.zoonza.punchout.auth.internal.application.dto;

import com.zoonza.punchout.user.api.UserInfo;

public record RefreshResult(String accessToken, String refreshToken, UserInfo user) {
}
