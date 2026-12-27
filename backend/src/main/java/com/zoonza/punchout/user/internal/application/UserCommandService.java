package com.zoonza.punchout.user.internal.application;

import com.zoonza.punchout.common.error.BusinessException;
import com.zoonza.punchout.user.api.RegisterUserCommand;
import com.zoonza.punchout.user.api.UserRegistrar;
import com.zoonza.punchout.user.internal.domain.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.UUID;
import java.util.function.Supplier;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class UserCommandService implements UserRegistrar {
    private static final int MAX_NICKNAME_ATTEMPTS = 5;

    private final UserRepository userRepository;
    private final Clock clock;

    @Override
    @Transactional
    public UUID register(RegisterUserCommand command) {
        Nickname nickname = generateUniqueNickname();
        User user = createUser(command, nickname);

        return userRepository.save(user).getId();
    }

    private User createUser(RegisterUserCommand command, Nickname nickname) {
        City city = convertInput(() -> City.fromNullable(command.city()));
        Industry industry = convertInput(() -> Industry.fromNullable(command.industry()));
        WorkSchedule workSchedule = convertInput(() -> WorkSchedule.weekdays(
                command.timeZone(), command.workStart(), command.workEnd()));

        return User.register(nickname, city, industry, workSchedule, clock.instant());
    }

    /** 사용자가 입력한 값을 바꾸다 난 오류만 400으로 알린다. 그 밖의 오류는 우리 버그라서 500으로 둔다. */
    private static <T> T convertInput(Supplier<T> conversion) {
        try {
            return conversion.get();
        } catch (IllegalArgumentException e) {
            throw new BusinessException(UserErrorCode.INVALID_USER_INFO, e);
        }
    }

    private Nickname generateUniqueNickname() {
        return Stream.generate(NicknameGenerator::generateNickname)
                .limit(MAX_NICKNAME_ATTEMPTS)
                .filter(nickname -> !userRepository.existsByNickname(nickname))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("닉네임 생성에 실패했습니다"));
    }
}
