package com.zoonza.punchout.user.internal.application;

import com.zoonza.punchout.user.api.RegisterUserCommand;
import com.zoonza.punchout.user.api.UserRegistrar;
import com.zoonza.punchout.user.internal.domain.User;
import com.zoonza.punchout.user.internal.domain.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserCommandService implements UserRegistrar {
    private final Clock clock;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public UUID register(RegisterUserCommand command) {
        User user = createUser(command);

        return userRepository.save(user).getId();
    }

    private User createUser(RegisterUserCommand command) {
        return User.register(
                command.workStart(),
                command.workEnd(),
                command.timeZone(),
                command.nickname(),
                command.city(),
                command.industry(),
                clock.instant());
    }
}
