package com.zoonza.punchout.user.internal.infrastructure.persistence;

import com.zoonza.punchout.user.internal.domain.Nickname;
import com.zoonza.punchout.user.internal.domain.User;
import com.zoonza.punchout.user.internal.domain.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class JpaUserRepository implements UserRepository {
    private final UserJpaRepository jpaRepository;

    @Override
    public User save(User user) {
        return jpaRepository.save(user);
    }

    @Override
    public Optional<User> findActiveById(UUID id) {
        return jpaRepository.findByIdAndDeletedAtIsNull(id);
    }

    @Override
    public boolean existsByNickname(Nickname nickname) {
        return jpaRepository.existsByProfileNickname(nickname);
    }
}
