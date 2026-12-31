package com.zoonza.punchout.user.internal.application;

import com.zoonza.punchout.user.internal.domain.Nickname;
import org.junit.jupiter.api.Test;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class RandomNicknameGeneratorTests {

	/** 동작 40개 × 동물 40개의 모든 조합이 사실상 한 번씩은 나올 만큼 뽑는다. */
	private static final int SAMPLES = 20_000;

	@Test
	void 어떤_단어가_뽑혀도_닉네임_규칙에_맞는_이름이_나온다() {
		// 규칙에 어긋나는 조합이 있으면 Nickname 생성자가 예외를 던진다
		assertThat(Stream.generate(RandomNicknameGenerator::generateNickname).limit(SAMPLES))
				.allSatisfy(value -> assertThat(new Nickname(value).value()).matches("([A-Z][a-z]+){2}[0-9]{4}"));
	}

	@Test
	void 늘_같은_단어만_뽑지는_않는다() {
		assertThat(Stream.generate(RandomNicknameGenerator::generateNickname).limit(100)
				.map(nickname -> nickname.replaceFirst("[0-9]{4}$", ""))
				.distinct())
				.hasSizeGreaterThan(1);
	}
}
