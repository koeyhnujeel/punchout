package com.zoonza.punchout.user.internal.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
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
		this.role = Objects.requireNonNull(role, "역할은 필수입니다");
		this.profile = Objects.requireNonNull(profile, "프로필은 필수입니다");
		this.createdAt = Objects.requireNonNull(createdAt, "가입 시각은 필수입니다");
	}

	public static User register(
			Nickname nickname,
			City city,
			Industry industry,
			WorkSchedule workSchedule,
			Instant now) {
		UserProfile profile = UserProfile.create(nickname, city, industry, workSchedule);
    	return new User(UserRole.MEMBER, profile, now);
	}
}
