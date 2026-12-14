package com.example.studentmanagement.auth;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证接口：登录、注销与查看当前账号。
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    private final JwtService jwtService;

    private final RevokedTokenService revokedTokenService;

    @PostMapping("/auth/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        UserAccount account = authService.authenticate(request.username(), request.password(), request.role());
        return new LoginResponse(jwtService.issue(account), "Bearer", jwtService.getExpirationSeconds());
    }

    @GetMapping("/me")
    public MeResponse me(@RequestAttribute(AuthInterceptor.CURRENT_USER) AuthenticatedUser user) {
        return new MeResponse(user.username(), user.name(), user.role().name());
    }

    /**
     * 注销当前凭证：写入黑名单后立即失效。重复注销会因凭证已失效而返回 401。
     */
    @PostMapping("/auth/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@RequestAttribute(AuthInterceptor.CURRENT_TOKEN) ParsedToken token) {
        revokedTokenService.revoke(token.jti(), token.expiresAt());
    }
}
