package com.zoonza.punchout.auth.internal.presentation.oauth2;

import com.zoonza.punchout.auth.internal.application.dto.LoginResult;
import com.zoonza.punchout.auth.internal.application.dto.RefreshResult;
import com.zoonza.punchout.auth.internal.application.dto.SignupCommand;
import com.zoonza.punchout.auth.internal.application.port.in.AuthUseCase;

/** Stub: 누가 로그인하든 정해 둔 결과를 돌려준다. */
record StubAuthUseCase(LoginResult loginResult) implements AuthUseCase {

	@Override
	public LoginResult login(String provider, String sub) {
		return loginResult;
	}

	@Override
	public String signup(SignupCommand command) {
		throw new UnsupportedOperationException("로그인 핸들러는 가입을 부르지 않는다");
	}

	@Override
	public RefreshResult refresh(String refreshToken) {
		throw new UnsupportedOperationException("로그인 핸들러는 재발급을 부르지 않는다");
	}

	@Override
	public void logout(String refreshToken) {
		throw new UnsupportedOperationException("로그인 핸들러는 로그아웃을 부르지 않는다");
	}
}
