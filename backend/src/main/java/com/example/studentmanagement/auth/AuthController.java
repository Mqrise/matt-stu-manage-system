package com.example.studentmanagement.auth;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证接口：登录与查看当前账号。
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    private final JwtService jwtService;

    @PostMapping("/auth/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        UserAccount account = authService.authenticate(request.username(), request.password());
        return new LoginResponse(jwtService.issue(account), "Bearer", jwtService.getExpirationSeconds());
    }

    @GetMapping("/me")
    public MeResponse me(@RequestAttribute(AuthInterceptor.CURRENT_USER) AuthenticatedUser user) {
        return new MeResponse(user.username(), user.name(), user.role().name());
    }
}
