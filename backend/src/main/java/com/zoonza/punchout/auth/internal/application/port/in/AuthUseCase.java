package com.zoonza.punchout.auth.internal.application.port.in;

import com.zoonza.punchout.auth.internal.application.dto.LoginResult;

public interface AuthUseCase {
    LoginResult login(String provider, String sub);
}
