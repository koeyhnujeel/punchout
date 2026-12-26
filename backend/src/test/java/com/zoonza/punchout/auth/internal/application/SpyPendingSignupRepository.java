package com.zoonza.punchout.auth.internal.application;

import com.zoonza.punchout.auth.internal.domain.PendingSignup;
import com.zoonza.punchout.auth.internal.domain.PendingSignupRepository;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Spy: 가입 대기 정보를 메모리에 두면서, 얼마 동안 저장하라고 했는지도 기록한다. */
class SpyPendingSignupRepository implements PendingSignupRepository {

	private final List<Saved> saved = new ArrayList<>();

	@Override
	public void save(String signupKey, PendingSignup pendingSignup, Duration ttl) {
		saved.add(new Saved(signupKey, pendingSignup, ttl));
	}

	@Override
	public Optional<PendingSignup> findBySignupKey(String signupKey) {
		return saved.stream()
				.filter(entry -> entry.signupKey().equals(signupKey))
				.map(Saved::pendingSignup)
				.findFirst();
	}

	@Override
	public void deleteBySignupKey(String signupKey) {
		saved.removeIf(entry -> entry.signupKey().equals(signupKey));
	}

	List<Saved> saved() {
		return saved;
	}

	record Saved(String signupKey, PendingSignup pendingSignup, Duration ttl) {
	}
}
