package com.zoonza.punchout.user.internal.application;

import com.zoonza.punchout.user.api.UserFinder;
import com.zoonza.punchout.user.api.UserInfo;
import com.zoonza.punchout.user.internal.application.port.in.UserQueryUseCase;
import com.zoonza.punchout.user.internal.domain.Nickname;
import com.zoonza.punchout.user.internal.domain.User;
import com.zoonza.punchout.user.internal.domain.UserRepository;
import com.zoonza.punchout.user.internal.domain.WorkSchedule;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class UserQueryService implements UserQueryUseCase, UserFinder {
    private static final int MAX_NICKNAME_ATTEMPTS = 5;

    private final UserRepository userRepository;

    @Override
    public String suggestNickname() {
        return Stream.generate(RandomNicknameGenerator::generateNickname)
                .limit(MAX_NICKNAME_ATTEMPTS)
                .filter(nickname -> !userRepository.existsByNickname(new Nickname(nickname)))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("닉네임 생성에 실패했습니다."));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserInfo> find(UUID userId) {
        return userRepository.findActiveById(userId).map(this::toUserInfo);
    }

    private UserInfo toUserInfo(User user) {
        WorkSchedule workSchedule = user.getProfile().getWorkSchedule();

        return new UserInfo(
                user.getRole().name(),
                user.getProfile().getNickname().value(),
                workSchedule.start(),
                workSchedule.end(),
                workSchedule.timeZone());
    }
}
