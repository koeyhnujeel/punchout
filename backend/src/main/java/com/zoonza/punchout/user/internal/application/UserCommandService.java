package com.zoonza.punchout.user.internal.application;

import com.zoonza.punchout.user.api.RegisterUserCommand;
import com.zoonza.punchout.user.api.UserRegistration;
import com.zoonza.punchout.user.internal.domain.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.UUID;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class UserCommandService implements UserRegistration {
    private static final int MAX_NICKNAME_ATTEMPTS = 5;

    private final UserRepository userRepository;
    private final Clock clock;

    @Override
    @Transactional
    public UUID register(RegisterUserCommand command) {
        City city = City.fromNullable(command.city());
        Industry industry = Industry.fromNullable(command.industry());
        Nickname nickname = generateUniqueNickname();
        WorkSchedule workSchedule = WorkSchedule.weekdays(command.timeZone(), command.workStart(), command.workEnd());

        User user = User.register(nickname, city, industry, workSchedule, clock.instant());

        return userRepository.save(user).getId();
    }

    private Nickname generateUniqueNickname() {
        return Stream.generate(NicknameGenerator::generateNickname)
                .limit(MAX_NICKNAME_ATTEMPTS)
                .filter(nickname -> !userRepository.existsByNickname(nickname))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("닉네임 생성에 실패했습니다"));
    }
}
