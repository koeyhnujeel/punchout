package com.zoonza.punchout.user.internal.domain;

public interface UserRepository {
    User save(User user);

    boolean existsByNickname(Nickname nickname);
}
