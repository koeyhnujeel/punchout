package com.zoonza.punchout.auth.internal.presentation.oauth2;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Slf4j
@Component
public class OAuth2LoginFailureHandler implements AuthenticationFailureHandler {
    private static final String ACCESS_DENIED = "access_denied";

    @Override
    public void onAuthenticationFailure(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException exception) throws IOException, ServletException {
        if (isCancelled(exception)) {
            response.sendRedirect("/");
            return;
        }

        log.warn("로그인에 실패했습니다. 다시 시도해 주세요", exception);
        response.sendRedirect("/?error=login_failed");
    }

    private boolean isCancelled(AuthenticationException exception) {
        return exception instanceof OAuth2AuthenticationException oauth2Exception
                && ACCESS_DENIED.equals(oauth2Exception.getError().getErrorCode());
    }
}
