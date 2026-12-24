package com.zoonza.punchout.auth.internal.fixture;

import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.config.oauth2.client.CommonOAuth2Provider;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;

public final class AuthorizationRequestFixture {

	private static final ClientRegistration GOOGLE = CommonOAuth2Provider.GOOGLE.getBuilder("google")
			.clientId("test-client")
			.clientSecret("test-secret")
			.scope("openid")
			.build();

	private AuthorizationRequestFixture() {
	}

	/** 구글 로그인을 시작할 때 스프링 시큐리티가 실제로 만드는 요청. 부를 때마다 state가 다르다. */
	public static OAuth2AuthorizationRequest googleAuthorizationRequest() {
		return new DefaultOAuth2AuthorizationRequestResolver(new InMemoryClientRegistrationRepository(GOOGLE))
				.resolve(new MockHttpServletRequest(), "google");
	}
}
