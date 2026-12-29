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
		this.nickname = Objects.requireNonNull(nickname, "user nickname cannot be null");
		this.city = city;
		this.industry = industry;
		this.workSchedule = Objects.requireNonNull(workSchedule, "user workSchedule cannot be null");
	}

	public static UserProfile create(
			String nickname,
			String city,
			String industry,
			LocalTime workStart,
			LocalTime workEnd,
			ZoneId timeZone) {
		return new UserProfile(
				new Nickname(nickname),
				City.fromNullable(city),
				Industry.fromNullable(industry),
				WorkSchedule.weekdays(timeZone, workStart, workEnd));
	}
}
