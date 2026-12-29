package com.zoonza.punchout.user.internal.presentation.rest;

import com.zoonza.punchout.user.internal.application.port.in.UserQueryUseCase;
import com.zoonza.punchout.user.internal.presentation.rest.dto.SuggestNicknameResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserController {
    private final UserQueryUseCase userQueryUseCase;

    @GetMapping("/nicknames/suggestion")
    public ResponseEntity<SuggestNicknameResponse> suggestNickname() {
        String nickname = userQueryUseCase.suggestNickname();

        return ResponseEntity.ok()
                .body(new SuggestNicknameResponse(nickname));
    }
}
