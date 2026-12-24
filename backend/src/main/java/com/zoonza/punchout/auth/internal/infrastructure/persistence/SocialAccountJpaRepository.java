package com.zoonza.punchout.auth.internal.infrastructure.persistence;

import com.zoonza.punchout.auth.internal.domain.AuthProvider;
import com.zoonza.punchout.auth.internal.domain.SocialAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SocialAccountJpaRepository extends JpaRepository<SocialAccount, UUID> {
    Optional<SocialAccount> findByProviderAndSub(AuthProvider provider, String sub);
}
