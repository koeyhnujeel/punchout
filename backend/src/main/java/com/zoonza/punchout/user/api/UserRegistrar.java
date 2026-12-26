package com.zoonza.punchout.user.api;

import java.util.UUID;

public interface UserRegistrar {
    UUID register(RegisterUserCommand command);
}
