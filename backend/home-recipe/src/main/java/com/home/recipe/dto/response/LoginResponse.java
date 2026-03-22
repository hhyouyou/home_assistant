package com.home.recipe.dto.response;

import com.home.recipe.entity.User;
import lombok.Data;

@Data
public class LoginResponse {

    private String token;
    private Long expiresIn; // Token expiration time in milliseconds
    private Long id;
    private String username;
    private String nickname;
    private String role;
    private String avatarUrl;
    private String userType; // "USER" or "GUEST"

    public static LoginResponse of(String token, User user, Long expiresIn) {
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setExpiresIn(expiresIn);
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setNickname(user.getNickname());
        response.setRole(user.getRole().name());
        response.setAvatarUrl(user.getAvatarUrl());
        response.setUserType("USER");
        return response;
    }

    public static LoginResponse guestToken(String token, Long expiresIn) {
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setExpiresIn(expiresIn);
        response.setUserType("GUEST");
        response.setRole("GUEST");
        return response;
    }
}
