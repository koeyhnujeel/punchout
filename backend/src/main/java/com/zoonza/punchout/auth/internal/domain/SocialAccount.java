package com.zoonza.punchout.auth.internal.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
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
		this.userId = userId;
		this.provider = provider;
		this.sub = sub;
		this.createdAt = createdAt;
	}

	public static SocialAccount link(UUID userId, AuthProvider provider, String sub, Instant now) {
		return new SocialAccount(userId, provider, sub, now);
	}
}
