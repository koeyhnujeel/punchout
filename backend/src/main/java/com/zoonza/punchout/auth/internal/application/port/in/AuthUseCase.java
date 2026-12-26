package com.zoonza.punchout.auth.internal.application.port.in;

import com.zoonza.punchout.auth.internal.application.dto.LoginResult;
import com.zoonza.punchout.auth.internal.application.dto.RefreshResult;
import com.zoonza.punchout.auth.internal.application.dto.SignupCommand;

public interface AuthUseCase {
    LoginResult login(String provider, String sub);

    String signup(SignupCommand command);

    RefreshResult refresh(String refreshToken);
}
