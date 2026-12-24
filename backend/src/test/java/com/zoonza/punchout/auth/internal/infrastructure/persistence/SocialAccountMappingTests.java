package com.zoonza.punchout.auth.internal.infrastructure.persistence;

import com.zoonza.punchout.auth.internal.domain.AuthProvider;
import com.zoonza.punchout.auth.internal.domain.SocialAccount;
import com.zoonza.punchout.testcontainers.MySqlTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import java.util.UUID;

import static com.zoonza.punchout.auth.internal.fixture.SocialAccountFixture.LINKED_AT;
import static com.zoonza.punchout.auth.internal.fixture.SocialAccountFixture.googleAccount;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@MySqlTest
class SocialAccountMappingTests {

	private static final UUID USER_ID = UUID.randomUUID();

	@Autowired
	TestEntityManager entityManager;

	@Test
	void 회원과_연결한_계정을_저장하면_그대로_다시_읽을_수_있다() {
		SocialAccount saved = entityManager.persistAndFlush(googleAccount(USER_ID, "google-1"));
		entityManager.clear();

		SocialAccount found = entityManager.find(SocialAccount.class, saved.getId());

		assertThat(found.getId().version()).isEqualTo(7);
		assertThat(found.getUserId()).isEqualTo(USER_ID);
		assertThat(found.getProvider()).isEqualTo(AuthProvider.GOOGLE);
		assertThat(found.getSub()).isEqualTo("google-1");
		assertThat(found.getCreatedAt()).isEqualTo(LINKED_AT);
	}

	@Test
	void 로그인_제공자는_enum_이름이_아니라_정해_둔_코드로_남는다() {
		entityManager.persistAndFlush(googleAccount(USER_ID, "google-1"));

		assertThat(entityManager.getEntityManager().createNativeQuery("SELECT provider FROM social_accounts")
				.getSingleResult()).isEqualTo("google");
	}

	@Test
	void 한_구글_계정을_두_회원에게_연결할_수_없다() {
		entityManager.persistAndFlush(googleAccount(USER_ID, "google-1"));

		assertThatThrownBy(() -> entityManager.persistAndFlush(googleAccount(UUID.randomUUID(), "google-1")))
				.hasStackTraceContaining("uq_social_accounts_provider_sub");
	}

	@Test
	void 한_회원에게_구글_계정을_두_개_연결할_수_없다() {
		entityManager.persistAndFlush(googleAccount(USER_ID, "google-1"));

		assertThatThrownBy(() -> entityManager.persistAndFlush(googleAccount(USER_ID, "google-2")))
				.hasStackTraceContaining("uq_social_accounts_user_provider");
	}
}
