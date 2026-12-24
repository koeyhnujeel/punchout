package com.zoonza.punchout.auth.internal.application;

import com.zoonza.punchout.auth.internal.domain.AuthProvider;
import com.zoonza.punchout.auth.internal.domain.SocialAccount;
import com.zoonza.punchout.auth.internal.domain.SocialAccountRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Fake: 연결된 소셜 계정을 메모리에 저장하고 찾아 준다. */
class FakeSocialAccountRepository implements SocialAccountRepository {

	private final List<SocialAccount> socialAccounts = new ArrayList<>();

	@Override
	public Optional<SocialAccount> findByProviderAndSub(AuthProvider provider, String sub) {
		return socialAccounts.stream()
				.filter(account -> account.getProvider() == provider && account.getSub().equals(sub))
				.findFirst();
	}

	@Override
	public SocialAccount save(SocialAccount socialAccount) {
		socialAccounts.add(socialAccount);
		return socialAccount;
	}
}
