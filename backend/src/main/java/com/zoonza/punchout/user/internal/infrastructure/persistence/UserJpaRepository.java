package com.zoonza.punchout.user.internal.infrastructure.persistence;

import com.zoonza.punchout.user.internal.domain.Nickname;
import com.zoonza.punchout.user.internal.domain.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserJpaRepository extends JpaRepository<User, UUID> {
    @EntityGraph(attributePaths = "profile")
    Optional<User> findByIdAndDeletedAtIsNull(UUID id);

    boolean existsByProfileNickname(Nickname nickname);
}
