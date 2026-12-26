package com.zoonza.punchout.user.internal.application;

import com.zoonza.punchout.user.api.UserFinder;
import com.zoonza.punchout.user.api.UserInfo;
import com.zoonza.punchout.user.internal.domain.User;
import com.zoonza.punchout.user.internal.domain.UserRepository;
import com.zoonza.punchout.user.internal.domain.WorkSchedule;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserQueryService implements UserFinder {
    private final UserRepository userRepository;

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
