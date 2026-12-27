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
@Table(name = "user_profiles")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserProfile {
	@Id
	@UuidGenerator(style = UuidGenerator.Style.VERSION_7)
	private UUID id;

	@Embedded
	private Nickname nickname;

	@Enumerated(EnumType.STRING)
	@Column(length = 32)
	private City city;

	@Enumerated(EnumType.STRING)
	@Column(length = 32)
	private Industry industry;

	@Embedded
	private WorkSchedule workSchedule;

	@UpdateTimestamp
	@Column(nullable = false)
	private Instant updatedAt;

	private UserProfile(Nickname nickname, City city, Industry industry, WorkSchedule workSchedule) {
		this.nickname = Objects.requireNonNull(nickname, "닉네임은 필수입니다");
		this.city = city;
		this.industry = industry;
		this.workSchedule = Objects.requireNonNull(workSchedule, "근무 일정은 필수입니다");
	}

	public static UserProfile create(Nickname nickname, City city, Industry industry, WorkSchedule workSchedule) {
		return new UserProfile(nickname, city, industry, workSchedule);
	}
}
