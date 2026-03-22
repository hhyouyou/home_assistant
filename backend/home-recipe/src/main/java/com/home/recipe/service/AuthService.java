package com.home.recipe.service;

import com.home.recipe.common.ResultCode;
import com.home.recipe.dto.request.LoginRequest;
import com.home.recipe.dto.response.LoginResponse;
import com.home.recipe.dto.response.UserResponse;
import com.home.recipe.entity.GuestCode;
import com.home.recipe.entity.User;
import com.home.recipe.exception.BusinessException;
import com.home.recipe.repository.GuestCodeRepository;
import com.home.recipe.repository.UserRepository;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final GuestCodeRepository guestCodeRepository;
    private final PasswordEncoder passwordEncoder;

    // Token expiration times (in hours)
    private static final int DEFAULT_TOKEN_EXPIRATION_HOURS = 24;
    private static final int REMEMBER_ME_EXPIRATION_HOURS = 24 * 30; // 30 days

    // Token info store
    private final Map<String, TokenInfo> tokenStore = new ConcurrentHashMap<>();
    private final Map<Long, String> userTokenStore = new ConcurrentHashMap<>();
    private final Map<String, TokenInfo> guestTokenStore = new ConcurrentHashMap<>();

    @Data
    @AllArgsConstructor
    public static class TokenInfo {
        private Long userId;
        private String token;
        private LocalDateTime createdAt;
        private LocalDateTime expiresAt;
        private boolean rememberMe;
        private String userType; // "USER" or "GUEST"
        private Long guestCodeId; // for guest tokens

        public boolean isExpired() {
            return LocalDateTime.now().isAfter(expiresAt);
        }
    }

    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BusinessException(ResultCode.USER_NOT_FOUND, "Username or password error"));

        if (!user.getIsActive()) {
            throw new BusinessException("Account is disabled");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.PASSWORD_ERROR, "Username or password error");
        }

        // Invalidate old token if exists
        String oldToken = userTokenStore.get(user.getId());
        if (oldToken != null) {
            tokenStore.remove(oldToken);
        }

        // Determine expiration time
        boolean rememberMe = Boolean.TRUE.equals(request.getRememberMe());
        int expirationHours = rememberMe ? REMEMBER_ME_EXPIRATION_HOURS : DEFAULT_TOKEN_EXPIRATION_HOURS;
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiresAt = now.plusHours(expirationHours);

        // Generate new token
        String token = UUID.randomUUID().toString().replace("-", "");
        TokenInfo tokenInfo = new TokenInfo(user.getId(), token, now, expiresAt, rememberMe, "USER", null);
        tokenStore.put(token, tokenInfo);
        userTokenStore.put(user.getId(), token);

        log.info("User {} logged in successfully (rememberMe: {})", user.getUsername(), rememberMe);

        long expiresIn = expirationHours * 60 * 60 * 1000L; // convert to milliseconds
        return LoginResponse.of(token, user, expiresIn);
    }

    public LoginResponse guestLogin(String guestCode) {
        GuestCode code = guestCodeRepository.findByCode(guestCode.toUpperCase())
                .orElseThrow(() -> new BusinessException("Invalid guest code"));

        if (!code.isValid()) {
            throw new BusinessException("Guest code has expired or been disabled");
        }

        // Increment usage
        code.incrementUsage();
        guestCodeRepository.save(code);

        // Generate guest token
        String token = UUID.randomUUID().toString().replace("-", "");
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiresAt = now.plusHours(DEFAULT_TOKEN_EXPIRATION_HOURS);

        TokenInfo tokenInfo = new TokenInfo(null, token, now, expiresAt, false, "GUEST", code.getId());
        guestTokenStore.put(token, tokenInfo);

        log.info("Guest logged in with code: {}", guestCode);

        long expiresIn = DEFAULT_TOKEN_EXPIRATION_HOURS * 60 * 60 * 1000L;
        return LoginResponse.guestToken(token, expiresIn);
    }

    public void logout(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        // Check user tokens
        TokenInfo userInfo = tokenStore.remove(token);
        if (userInfo != null && userInfo.getUserId() != null) {
            userTokenStore.remove(userInfo.getUserId());
            log.info("User {} logged out", userInfo.getUserId());
            return;
        }

        // Check guest tokens
        TokenInfo guestInfo = guestTokenStore.remove(token);
        if (guestInfo != null) {
            log.info("Guest logged out");
        }
    }

    public UserResponse getCurrentUser(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        // Check user tokens
        TokenInfo tokenInfo = tokenStore.get(token);
        if (tokenInfo != null) {
            if (tokenInfo.isExpired()) {
                tokenStore.remove(token);
                userTokenStore.remove(tokenInfo.getUserId());
                throw new BusinessException(ResultCode.UNAUTHORIZED, "Token expired, please login again");
            }

            User user = userRepository.findById(tokenInfo.getUserId())
                    .orElseThrow(() -> new BusinessException(ResultCode.USER_NOT_FOUND));
            return UserResponse.from(user);
        }

        // Check guest tokens
        TokenInfo guestInfo = guestTokenStore.get(token);
        if (guestInfo != null) {
            if (guestInfo.isExpired()) {
                guestTokenStore.remove(token);
                throw new BusinessException(ResultCode.UNAUTHORIZED, "Guest session expired");
            }
            return UserResponse.guest();
        }

        throw new BusinessException(ResultCode.UNAUTHORIZED, "Invalid token, please login again");
    }

    public Long validateToken(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        // Check user tokens
        TokenInfo tokenInfo = tokenStore.get(token);
        if (tokenInfo != null) {
            if (tokenInfo.isExpired()) {
                tokenStore.remove(token);
                userTokenStore.remove(tokenInfo.getUserId());
                return null;
            }
            return tokenInfo.getUserId();
        }

        // Check guest tokens
        TokenInfo guestInfo = guestTokenStore.get(token);
        if (guestInfo != null) {
            if (guestInfo.isExpired()) {
                guestTokenStore.remove(token);
                return null;
            }
            // Return special value for guest (-1)
            return -1L;
        }

        return null;
    }

    public boolean isAuthenticated(String token) {
        return validateToken(token) != null;
    }

    public boolean isGuest(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        TokenInfo guestInfo = guestTokenStore.get(token);
        return guestInfo != null && !guestInfo.isExpired();
    }

    // Clean up expired tokens (can be called periodically)
    public void cleanupExpiredTokens() {
        LocalDateTime now = LocalDateTime.now();

        tokenStore.entrySet().removeIf(entry -> entry.getValue().isExpired());
        guestTokenStore.entrySet().removeIf(entry -> entry.getValue().isExpired());

        log.debug("Cleaned up expired tokens");
    }
}
