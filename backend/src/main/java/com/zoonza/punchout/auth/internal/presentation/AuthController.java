package com.zoonza.punchout.auth.internal.presentation;

import com.zoonza.punchout.auth.internal.application.port.in.AuthUseCase;
import com.zoonza.punchout.auth.internal.presentation.dto.SignupRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthUseCase authUseCase;
    private final AuthCookieFactory authCookieFactory;

    @PostMapping("/signup")
    public ResponseEntity<Void> signup(
            @Valid @RequestBody SignupRequest request,
            @CookieValue(name = AuthCookieFactory.SIGNUP_KEY, required = false) String signupKey) {
        String refreshToken = authUseCase.signup(request.toCommand(signupKey));

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE,
                        authCookieFactory.refreshToken(refreshToken).toString(),
                        authCookieFactory.expiredSignupKey().toString())
                .build();
    }
}
