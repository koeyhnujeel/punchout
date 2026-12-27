package com.zoonza.punchout.auth.internal.application;

import com.zoonza.punchout.auth.internal.domain.RefreshToken;
import com.zoonza.punchout.auth.internal.domain.RefreshTokenRepository;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Spy: 누구의 토큰을 얼마 동안 저장하고 교체하라고 했는지 기록한다. 지금 유효한 토큰만 교체해 준다. */
class SpyRefreshTokenRepository implements RefreshTokenRepository {

	private final List<Saved> saved = new ArrayList<>();
	private final List<Duration> gracePeriods = new ArrayList<>();

	@Override
	public void save(UUID userId, RefreshToken refreshToken, Duration ttl) {
		saved.add(new Saved(userId, refreshToken, ttl));
	}

	@Override
	public Optional<UUID> findUserIdByFamilyId(UUID familyId) {
		return saved.stream()
				.filter(entry -> entry.refreshToken().getFamilyId().equals(familyId))
				.map(Saved::userId)
				.findFirst();
	}

	@Override
	public boolean rotate(RefreshToken presented, RefreshToken next, Duration ttl, Duration gracePeriod) {
		Optional<Saved> current = saved.stream()
				.filter(entry -> entry.refreshToken().value().equals(presented.value()))
				.findFirst();
		current.ifPresent(entry -> {
			saved.remove(entry);
			saved.add(new Saved(entry.userId(), next, ttl));
			gracePeriods.add(gracePeriod);
		});
		return current.isPresent();
	}

	@Override
	public void deleteByFamilyId(UUID familyId) {
		saved.removeIf(entry -> entry.refreshToken().getFamilyId().equals(familyId));
	}

	List<Duration> gracePeriods() {
		return gracePeriods;
	}

	List<Saved> saved() {
		return saved;
	}

	record Saved(UUID userId, RefreshToken refreshToken, Duration ttl) {
	}
}
