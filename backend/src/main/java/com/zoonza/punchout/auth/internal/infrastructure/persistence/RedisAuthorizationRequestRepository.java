package com.zoonza.punchout.auth.internal.infrastructure.persistence;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.jackson.SecurityJacksonModules;
import org.springframework.security.oauth2.client.web.AuthorizationRequestRepository;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;
import org.springframework.security.oauth2.core.endpoint.OAuth2ParameterNames;
import org.springframework.stereotype.Component;
import org.springframework.web.util.WebUtils;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;

@Component
public class RedisAuthorizationRequestRepository implements AuthorizationRequestRepository<OAuth2AuthorizationRequest> {
    private static final String STATE_COOKIE = "oauth2_state";
    private static final Duration TTL = Duration.ofMinutes(10);

    private final StringRedisTemplate redisTemplate;
    private final JsonMapper jsonMapper;

    public RedisAuthorizationRequestRepository(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
        this.jsonMapper = JsonMapper.builder()
                .addModules(SecurityJacksonModules.getModules(getClass().getClassLoader()))
                .build();
    }

    @Override
    public void saveAuthorizationRequest(
            OAuth2AuthorizationRequest authorizationRequest,
            HttpServletRequest request,
            HttpServletResponse response) {
        if (authorizationRequest == null) {
            removeAuthorizationRequest(request, response);
            return;
        }

        String state = authorizationRequest.getState();

        redisTemplate.opsForValue()
                .set(getKey(state), jsonMapper.writeValueAsString(authorizationRequest), TTL);
        addStateCookie(response, state, TTL);
    }

    @Override
    public OAuth2AuthorizationRequest loadAuthorizationRequest(HttpServletRequest request) {
        if (!isStartedByThisBrowser(request)) {
            return null;
        }

        return deserialize(redisTemplate.opsForValue().get(getKey(getState(request))));
    }

    @Override
    public OAuth2AuthorizationRequest removeAuthorizationRequest(
            HttpServletRequest request,
            HttpServletResponse response) {
        if (!isStartedByThisBrowser(request)) {
            return null;
        }

        addStateCookie(response, "", Duration.ZERO);
        return deserialize(redisTemplate.opsForValue().getAndDelete(getKey(getState(request))));
    }

    private boolean isStartedByThisBrowser(HttpServletRequest request) {
        String state = getState(request);
        Cookie cookie = WebUtils.getCookie(request, STATE_COOKIE);

        return state != null && cookie != null && state.equals(cookie.getValue());
    }

    private String getState(HttpServletRequest request) {
        return request.getParameter(OAuth2ParameterNames.STATE);
    }

    private OAuth2AuthorizationRequest deserialize(String json) {
        return json == null ? null : jsonMapper.readValue(json, OAuth2AuthorizationRequest.class);
    }

    private void addStateCookie(HttpServletResponse response, String value, Duration maxAge) {
        ResponseCookie cookie = ResponseCookie.from(STATE_COOKIE, value)
                .httpOnly(true)
                .secure(true)
                .sameSite("Lax")
                .path("/")
                .maxAge(maxAge)
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    private String getKey(String state) {
        return "oauth2-request:" + state;
    }
}
