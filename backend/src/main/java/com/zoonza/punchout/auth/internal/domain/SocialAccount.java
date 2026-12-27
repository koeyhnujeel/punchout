package com.zoonza.punchout.auth.internal.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "social_accounts")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SocialAccount {
	@Id
	@UuidGenerator(style = UuidGenerator.Style.VERSION_7)
	private UUID id;

	@Column(nullable = false, updatable = false)
	private UUID userId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, updatable = false, length = 20)
	private AuthProvider provider;

	@Column(nullable = false, updatable = false)
	private String sub;

	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	private SocialAccount(UUID userId, AuthProvider provider, String sub, Instant createdAt) {
		this.userId = Objects.requireNonNull(userId, "회원 ID는 필수입니다");
		this.provider = Objects.requireNonNull(provider, "로그인 제공자는 필수입니다");
		this.sub = Objects.requireNonNull(sub, "로그인 제공자의 회원 식별자는 필수입니다");
		this.createdAt = Objects.requireNonNull(createdAt, "연결 시각은 필수입니다");
	}

	public static SocialAccount link(UUID userId, AuthProvider provider, String sub, Instant now) {
		return new SocialAccount(userId, provider, sub, now);
	}
}
