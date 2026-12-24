package com.zoonza.punchout.auth.internal.infrastructure.persistence;

import com.zoonza.punchout.auth.internal.domain.AuthProvider;
import com.zoonza.punchout.auth.internal.domain.SocialAccount;
import com.zoonza.punchout.testcontainers.MySqlTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.UUID;

import static com.zoonza.punchout.auth.internal.fixture.SocialAccountFixture.googleAccount;
import static org.assertj.core.api.Assertions.assertThat;

@MySqlTest
class JpaSocialAccountRepositoryTests {

	private static final UUID USER_ID = UUID.randomUUID();

	@Autowired
	SocialAccountJpaRepository jpaRepository;

	JpaSocialAccountRepository socialAccountRepository;

	@BeforeEach
	void 구글_계정_두_개를_저장해_둔다() {
		socialAccountRepository = new JpaSocialAccountRepository(jpaRepository);
		socialAccountRepository.save(googleAccount(USER_ID, "Google-1"));
		socialAccountRepository.save(googleAccount(UUID.randomUUID(), "google-2"));
	}

	@Test
	void 제공자와_sub가_모두_같은_계정을_찾는다() {
		assertThat(socialAccountRepository.findByProviderAndSub(AuthProvider.GOOGLE, "Google-1"))
				.map(SocialAccount::getUserId)
				.contains(USER_ID);
	}

	@Test
	void 대소문자가_다른_sub는_다른_사람의_계정으로_본다() {
		assertThat(socialAccountRepository.findByProviderAndSub(AuthProvider.GOOGLE, "google-1")).isEmpty();
	}
}
