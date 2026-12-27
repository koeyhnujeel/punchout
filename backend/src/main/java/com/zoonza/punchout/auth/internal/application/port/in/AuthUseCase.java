package com.zoonza.punchout.auth.internal.application.port.in;

import com.zoonza.punchout.auth.internal.application.dto.LoginResult;
import com.zoonza.punchout.auth.internal.application.dto.RefreshResult;
import com.zoonza.punchout.auth.internal.application.dto.SignupCommand;

public interface AuthUseCase {
    LoginResult login(String provider, String sub);

    String signup(SignupCommand command);

    RefreshResult refresh(String refreshToken);

    /** 이 기기의 로그인만 끊는다. 이미 끊긴 로그인이면 아무 일도 하지 않는다. */
    void logout(String refreshToken);
}
