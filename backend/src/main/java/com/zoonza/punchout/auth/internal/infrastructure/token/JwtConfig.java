package com.zoonza.punchout.auth.internal.infrastructure.token;

import com.zoonza.punchout.auth.internal.application.TokenProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

@Configuration(proxyBeanMethods = false)
class JwtConfig {
    static final String ROLE_CLAIM = "role";
    private static final int MIN_KEY_BYTES = 32;

    @Bean
    JwtEncoder jwtEncoder(TokenProperties tokenProperties) {
        return NimbusJwtEncoder
                .withSecretKey(secretKey(tokenProperties))
                .algorithm(MacAlgorithm.HS256).build();
    }

    @Bean
    JwtDecoder jwtDecoder(TokenProperties tokenProperties) {
        return NimbusJwtDecoder
                .withSecretKey(secretKey(tokenProperties))
                .macAlgorithm(MacAlgorithm.HS256).build();
    }

    @Bean
    JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter authoritiesConverter = new JwtGrantedAuthoritiesConverter();
        authoritiesConverter.setAuthoritiesClaimName(ROLE_CLAIM);
        authoritiesConverter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter authenticationConverter = new JwtAuthenticationConverter();
        authenticationConverter.setJwtGrantedAuthoritiesConverter(authoritiesConverter);

        return authenticationConverter;
    }

    private static SecretKey secretKey(TokenProperties tokenProperties) {
        if (tokenProperties.secretKey() == null) {
            throw new IllegalStateException("auth.token.secret-key 설정이 필요합니다");
        }

        byte[] key = decode(tokenProperties.secretKey());
        if (key.length < MIN_KEY_BYTES) {
            throw new IllegalStateException("auth.token.secret-key는 32바이트 이상이어야 합니다");
        }

        return new SecretKeySpec(key, "HmacSHA256");
    }

    private static byte[] decode(String secretKey) {
        try {
            return Base64.getDecoder().decode(secretKey);
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("auth.token.secret-key는 Base64로 인코딩한 값이어야 합니다", e);
        }
    }
}
