package com.zoonza.punchout.account.internal.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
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
	private Industry industry;

	@Column
	private Instant industryAnsweredAt;

	@Embedded
	private WorkSchedule workSchedule;

	@UpdateTimestamp
	@Column(nullable = false)
	private Instant updatedAt;

	UserProfile(Nickname nickname, WorkSchedule workSchedule) {
		this.nickname = nickname;
		this.workSchedule = workSchedule;
	}
}
