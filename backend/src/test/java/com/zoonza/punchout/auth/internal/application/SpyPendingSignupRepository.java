package com.zoonza.punchout.auth.internal.application;

import com.zoonza.punchout.auth.internal.domain.PendingSignup;
import com.zoonza.punchout.auth.internal.domain.PendingSignupRepository;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/** Spy: 어떤 가입 대기 정보를 얼마 동안 저장하라고 했는지 기록한다. 포트에 조회 기능이 없어 저장 요청으로 확인한다. */
class SpyPendingSignupRepository implements PendingSignupRepository {

	private final List<Saved> saved = new ArrayList<>();

	@Override
	public void save(String signupKey, PendingSignup pendingSignup, Duration ttl) {
		saved.add(new Saved(signupKey, pendingSignup, ttl));
	}

	List<Saved> saved() {
		return saved;
	}

	record Saved(String signupKey, PendingSignup pendingSignup, Duration ttl) {
	}
}
