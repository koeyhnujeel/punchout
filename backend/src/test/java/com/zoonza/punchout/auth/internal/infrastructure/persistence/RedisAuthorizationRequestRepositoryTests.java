package com.zoonza.punchout.auth.internal.infrastructure.persistence;

import com.zoonza.punchout.testcontainers.RedisTest;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;

import java.util.concurrent.TimeUnit;

import static com.zoonza.punchout.auth.internal.fixture.AuthorizationRequestFixture.googleAuthorizationRequest;
import static org.assertj.core.api.Assertions.assertThat;

@RedisTest
class RedisAuthorizationRequestRepositoryTests {

	@Autowired
	StringRedisTemplate redisTemplate;

	private final OAuth2AuthorizationRequest saved = googleAuthorizationRequest();
	private final MockHttpServletResponse loginResponse = new MockHttpServletResponse();
	private final MockHttpServletResponse callbackResponse = new MockHttpServletResponse();

	private RedisAuthorizationRequestRepository repository;

	@BeforeEach
	void 구글_로그인을_시작한다() {
		repository = new RedisAuthorizationRequestRepository(redisTemplate);
		repository.saveAuthorizationRequest(saved, new MockHttpServletRequest(), loginResponse);
	}

	@Nested
	@DisplayName("로그인을 시작할 때")
	class Save {

		@Test
		void 로그인을_마치지_않으면_10분_뒤_저절로_지워진다() {
			assertThat(redisTemplate.getExpire(key(), TimeUnit.SECONDS)).isBetween(540L, 600L);
		}

		@Test
		void 구글에서_돌아올_때도_실려_오도록_Lax_쿠키를_준다() {
			assertThat(loginResponse.getHeader("Set-Cookie"))
					.startsWith("oauth2_state=" + saved.getState() + ";")
					.contains("Path=/", "Max-Age=600", "Secure", "HttpOnly", "SameSite=Lax");
		}
	}

	@Nested
	@DisplayName("구글에서 돌아왔을 때")
	class Callback {

		@Test
		void 저장한_요청을_잃어버린_값_없이_돌려준다() {
			OAuth2AuthorizationRequest found = repository.removeAuthorizationRequest(
					callback(saved.getState(), saved.getState()), callbackResponse);

			assertThat(found).usingRecursiveComparison().isEqualTo(saved);
			assertThat(found.getAttributes()).containsKeys("nonce", "code_verifier", "registration_id");
		}

		@Test
		void 한_번_꺼낸_요청은_다시_쓸_수_없다() {
			MockHttpServletRequest callback = callback(saved.getState(), saved.getState());
			repository.removeAuthorizationRequest(callback, callbackResponse);

			assertThat(repository.removeAuthorizationRequest(callback, callbackResponse)).isNull();
			assertThat(callbackResponse.getHeader("Set-Cookie")).startsWith("oauth2_state=;").contains("Max-Age=0");
		}

		@Test
		void 조회만_하면_요청이_지워지지_않는다() {
			MockHttpServletRequest callback = callback(saved.getState(), saved.getState());

			assertThat(repository.loadAuthorizationRequest(callback)).isNotNull();
			assertThat(repository.loadAuthorizationRequest(callback)).isNotNull();
		}

		@Test
		void 로그인을_시작한_브라우저가_아니면_요청을_내주지_않고_남겨_둔다() {
			assertThat(repository.removeAuthorizationRequest(callback(saved.getState(), null), callbackResponse)).isNull();
			assertThat(repository.removeAuthorizationRequest(callback(saved.getState(), "other"), callbackResponse)).isNull();
			assertThat(repository.loadAuthorizationRequest(callback(saved.getState(), "other"))).isNull();

			assertThat(redisTemplate.hasKey(key())).isTrue();
		}

		@Test
		void state가_없는_요청은_무시한다() {
			assertThat(repository.removeAuthorizationRequest(callback(null, saved.getState()), callbackResponse)).isNull();
		}
	}

	@Test
	void 빈_요청을_저장하면_저장해_둔_요청과_쿠키를_지운다() {
		repository.saveAuthorizationRequest(null, callback(saved.getState(), saved.getState()), callbackResponse);

		assertThat(redisTemplate.hasKey(key())).isFalse();
		assertThat(callbackResponse.getHeader("Set-Cookie")).startsWith("oauth2_state=;").contains("Max-Age=0");
	}

	private String key() {
		return "oauth2-request:" + saved.getState();
	}

	private static MockHttpServletRequest callback(String state, String cookieValue) {
		MockHttpServletRequest request = new MockHttpServletRequest();
		if (state != null) {
			request.setParameter("state", state);
		}
		if (cookieValue != null) {
			request.setCookies(new Cookie("oauth2_state", cookieValue));
		}
		return request;
	}
}
