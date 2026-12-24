package com.zoonza.punchout.auth.internal.fixture;

import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;

public final class OAuth2LoginFixture {

	private OAuth2LoginFixture() {
	}

	/** 구글 로그인을 마친 뒤 스프링 시큐리티가 성공 핸들러에 넘겨주는 인증 정보 */
	public static OAuth2AuthenticationToken googleLogin(String sub) {
		OidcIdToken idToken = OidcIdToken.withTokenValue("id-token").subject(sub).build();
		DefaultOidcUser user = new DefaultOidcUser(AuthorityUtils.NO_AUTHORITIES, idToken);

		return new OAuth2AuthenticationToken(user, user.getAuthorities(), "google");
	}
}
