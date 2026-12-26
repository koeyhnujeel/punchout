package com.zoonza.punchout.auth.internal.infrastructure.token;

import com.zoonza.punchout.auth.internal.application.TokenProperties;
import com.zoonza.punchout.auth.internal.application.port.out.AccessTokenIssuer;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class JwtAccessTokenIssuer implements AccessTokenIssuer {
    private final Clock clock;
    private final JwtEncoder jwtEncoder;
    private final TokenProperties tokenProperties;

    @Override
    public String issue(UUID userId, String role) {
        Instant now = clock.instant();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(userId.toString())
                .claim(JwtConfig.ROLE_CLAIM, role)
                .issuedAt(now)
                .expiresAt(now.plus(tokenProperties.accessTokenTtl()))
                .build();

        return jwtEncoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
    }
}
