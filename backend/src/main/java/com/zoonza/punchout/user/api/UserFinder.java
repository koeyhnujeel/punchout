package com.zoonza.punchout.user.api;

import java.util.Optional;
import java.util.UUID;

public interface UserFinder {
    Optional<UserInfo> find(UUID userId);
}
