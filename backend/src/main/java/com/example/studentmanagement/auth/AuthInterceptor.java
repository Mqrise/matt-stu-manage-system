package com.example.studentmanagement.auth;

import com.example.studentmanagement.common.exception.ForbiddenException;
import com.example.studentmanagement.common.exception.UnauthorizedException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;

/**
 * 认证拦截器：校验 Authorization: Bearer 凭证，把当前账号放入请求属性供控制器读取。
 */
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    /** 请求属性名，控制器用 @RequestAttribute 读取当前账号。 */
    public static final String CURRENT_USER = "currentUser";

    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtService jwtService;

    private final AuthService authService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }

        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (!StringUtils.hasText(header) || !header.startsWith(BEARER_PREFIX)) {
            throw new UnauthorizedException("未登录或登录已过期");
        }

        String token = header.substring(BEARER_PREFIX.length()).trim();
        String username = jwtService.parseUsername(token);
        UserAccount account = authService.findActiveAccount(username);
        AuthenticatedUser user = new AuthenticatedUser(
                account.getId(),
                account.getUsername(),
                account.getDisplayName(),
                account.getRole());
        request.setAttribute(CURRENT_USER, user);
        checkRole(handler, user);
        return true;
    }

    private void checkRole(Object handler, AuthenticatedUser user) {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return;
        }
        RequireRole requireRole = handlerMethod.getMethodAnnotation(RequireRole.class);
        if (requireRole == null) {
            requireRole = handlerMethod.getBeanType().getAnnotation(RequireRole.class);
        }
        if (requireRole != null && Arrays.stream(requireRole.value()).noneMatch(role -> role == user.role())) {
            throw new ForbiddenException("没有访问该资源的权限");
        }
    }
}
