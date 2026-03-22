package com.home.recipe.dto.response;

import com.home.recipe.entity.User;
import lombok.Data;

@Data
public class UserResponse {

    private Long id;
    private String username;
    private String nickname;
    private String role;
    private String avatarUrl;
    private String userType; // "USER" or "GUEST"

    public static UserResponse from(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setNickname(user.getNickname());
        response.setRole(user.getRole().name());
        response.setAvatarUrl(user.getAvatarUrl());
        response.setUserType("USER");
        return response;
    }

    public static UserResponse guest() {
        UserResponse response = new UserResponse();
        response.setRole("GUEST");
        response.setUserType("GUEST");
        response.setNickname("访客");
        return response;
    }
}
