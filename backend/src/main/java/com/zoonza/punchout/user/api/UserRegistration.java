package com.zoonza.punchout.user.api;

import java.util.UUID;

public interface UserRegistration {
    UUID register(RegisterUserCommand command);
}
