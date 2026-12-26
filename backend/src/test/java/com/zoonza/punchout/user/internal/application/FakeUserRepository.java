package com.zoonza.punchout.user.internal.application;

import com.zoonza.punchout.user.internal.domain.Nickname;
import com.zoonza.punchout.user.internal.domain.User;
import com.zoonza.punchout.user.internal.domain.UserRepository;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Fake: 메모리에 저장하고, DB처럼 저장할 때 ID를 붙이고 닉네임의 대소문자를 구분하지 않는다. */
class FakeUserRepository implements UserRepository {

	private final Map<UUID, User> users = new LinkedHashMap<>();

	@Override
	public User save(User user) {
		if (user.getId() == null) {
			ReflectionTestUtils.setField(user, "id", UUID.randomUUID());
		}
		users.put(user.getId(), user);
		return user;
	}

	@Override
	public Optional<User> findActiveById(UUID id) {
		return Optional.ofNullable(users.get(id)).filter(user -> user.getDeletedAt() == null);
	}

	@Override
	public boolean existsByNickname(Nickname nickname) {
		return users.values().stream()
				.anyMatch(user -> user.getProfile().getNickname().value().equalsIgnoreCase(nickname.value()));
	}

	User get(UUID id) {
		return users.get(id);
	}

	boolean isEmpty() {
		return users.isEmpty();
	}
}
