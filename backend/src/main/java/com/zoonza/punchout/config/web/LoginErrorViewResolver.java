package com.zoonza.punchout.config.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.webmvc.autoconfigure.error.ErrorViewResolver;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.ModelAndView;

import java.util.Map;

/**
 * 로그인은 fetch가 아니라 페이지 이동이라서, 서버 오류가 나면 Spring의 기본 오류 화면이 그대로 보인다.
 * 대신 메인 화면으로 보내 다시 시도하게 한다.
 */
@Component
class LoginErrorViewResolver implements ErrorViewResolver {

    @Override
    public ModelAndView resolveErrorView(HttpServletRequest request, HttpStatus status, Map<String, Object> model) {
        if (status.is5xxServerError() && isLoginPath(String.valueOf(model.get("path")))) {
            return new ModelAndView("redirect:/?error=login_failed");
        }

        return null;
    }

    private boolean isLoginPath(String path) {
        return path.startsWith("/oauth2/authorization/") || path.startsWith("/login/oauth2/");
    }
}
