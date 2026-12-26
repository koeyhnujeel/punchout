package com.zoonza.punchout.auth.internal.application.port.out;

import java.util.UUID;

public interface AccessTokenIssuer {
    String issue(UUID userId, String role);
}
