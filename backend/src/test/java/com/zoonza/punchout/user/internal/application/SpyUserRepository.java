package com.zoonza.punchout.user.internal.application;

import com.zoonza.punchout.user.internal.domain.Nickname;

import java.util.ArrayList;
import java.util.List;

/**
 * Spy: 어떤 닉네임을 물어봤는지 기록하고, 처음 몇 번은 이미 쓰는 닉네임이라고 답한다.
 * 닉네임은 무작위로 뽑혀서, 겹치는 닉네임을 미리 저장해 두는 방법으로는 중복 상황을 만들 수 없다.
 */
class SpyUserRepository extends FakeUserRepository {

	private final int takenCount;
	private final List<Nickname> askedNicknames = new ArrayList<>();

	private SpyUserRepository(int takenCount) {
		this.takenCount = takenCount;
	}

	static SpyUserRepository firstNicknamesTaken(int takenCount) {
		return new SpyUserRepository(takenCount);
	}

	@Override
	public boolean existsByNickname(Nickname nickname) {
		askedNicknames.add(nickname);
		return askedNicknames.size() <= takenCount;
	}

	List<Nickname> askedNicknames() {
		return askedNicknames;
	}
}
