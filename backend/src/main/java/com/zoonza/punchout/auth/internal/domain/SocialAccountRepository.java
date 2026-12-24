package com.zoonza.punchout.auth.internal.domain;

import java.util.Optional;

public interface SocialAccountRepository {
    Optional<SocialAccount> findByProviderAndSub(AuthProvider provider, String sub);

    SocialAccount save(SocialAccount socialAccount);
}
