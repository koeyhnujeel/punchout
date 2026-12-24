package com.zoonza.punchout.auth.internal.infrastructure.persistence;

import com.zoonza.punchout.auth.internal.domain.AuthProvider;
import com.zoonza.punchout.auth.internal.domain.SocialAccount;
import com.zoonza.punchout.auth.internal.domain.SocialAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class JpaSocialAccountRepository implements SocialAccountRepository {
    private final SocialAccountJpaRepository jpaRepository;

    @Override
    public Optional<SocialAccount> findByProviderAndSub(AuthProvider provider, String sub) {
        return jpaRepository.findByProviderAndSub(provider, sub);
    }

    @Override
    public SocialAccount save(SocialAccount socialAccount) {
        return jpaRepository.save(socialAccount);
    }
}
