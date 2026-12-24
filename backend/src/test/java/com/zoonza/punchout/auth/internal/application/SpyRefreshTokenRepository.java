package com.zoonza.punchout.auth.internal.application;

import com.zoonza.punchout.auth.internal.domain.RefreshToken;
import com.zoonza.punchout.auth.internal.domain.RefreshTokenRepository;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Spy: 누구의 토큰을 얼마 동안 저장하라고 했는지 기록한다. 포트에 조회 기능이 없어 저장 요청으로 확인한다. */
class SpyRefreshTokenRepository implements RefreshTokenRepository {

	private final List<Saved> saved = new ArrayList<>();

	@Override
	public void save(UUID userId, RefreshToken refreshToken, Duration ttl) {
		saved.add(new Saved(userId, refreshToken, ttl));
	}

	List<Saved> saved() {
		return saved;
	}

	record Saved(UUID userId, RefreshToken refreshToken, Duration ttl) {
	}
}
