package com.example.studentmanagement.user;

import com.example.studentmanagement.auth.AuthInterceptor;
import com.example.studentmanagement.auth.AuthenticatedUser;
import com.example.studentmanagement.common.api.ApiError;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 当前登录账号的自助操作：所有角色都可以修改自己的密码。
 */
@RestController
@RequestMapping("/api/me")
@RequiredArgsConstructor
public class MePasswordController {

    private final UserService userService;

    @PutMapping("/password")
    public ResponseEntity<Object> changePassword(
            @RequestAttribute(AuthInterceptor.CURRENT_USER) AuthenticatedUser user,
            @Valid @RequestBody ChangePasswordRequest request) {
        if (!userService.changeOwnPassword(user.id(), request)) {
            return ResponseEntity.badRequest()
                    .body(new ApiError("INVALID_PARAMETER", "原密码错误", null));
        }
        return ResponseEntity.ok().build();
    }
}
