package com.home.recipe.interceptor;

import com.home.recipe.common.ResultCode;
import com.home.recipe.exception.BusinessException;
import com.home.recipe.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private final AuthService authService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // Skip OPTIONS requests (CORS preflight)
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String token = request.getHeader("Authorization");

        if (token == null || token.isEmpty()) {
            throw new BusinessException(ResultCode.LOGIN_REQUIRED, "Please login first");
        }

        Long userId = authService.validateToken(token);
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "Token expired, please login again");
        }

        // Store user ID in request attribute for later use
        request.setAttribute("userId", userId);
        return true;
    }
}
