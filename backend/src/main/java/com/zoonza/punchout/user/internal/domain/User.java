package com.zoonza.punchout.user.internal.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User {
	@Id
	@UuidGenerator(style = UuidGenerator.Style.VERSION_7)
	private UUID id;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private UserRole role;

	@OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
	@JoinColumn(name = "profile_id")
	private UserProfile profile;

	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	@UpdateTimestamp
	@Column(nullable = false)
	private Instant updatedAt;

	private Instant deletedAt;

	private User(
			UserRole role,
			UserProfile profile,
			Instant createdAt) {
		this.role = Objects.requireNonNull(role, "user role cannot be null") ;
		this.profile = Objects.requireNonNull(profile, "user profile cannot be null");
		this.createdAt = Objects.requireNonNull(createdAt, "user created at cannot be null");
	}

	public static User register(
			LocalTime workStart,
			LocalTime workEnd,
			ZoneId timeZone,
			String nickname,
			String city,
			String industry,
			Instant now) {
		UserProfile profile = UserProfile.create(nickname, city, industry, workStart, workEnd, timeZone);

    	return new User(UserRole.MEMBER, profile, now);
	}
}
