package com.home.recipe.controller;

import com.home.recipe.common.Result;
import com.home.recipe.dto.request.GuestLoginRequest;
import com.home.recipe.dto.request.LoginRequest;
import com.home.recipe.dto.response.LoginResponse;
import com.home.recipe.dto.response.UserResponse;
import com.home.recipe.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return Result.success("Login successful", response);
    }

    @PostMapping("/guest-login")
    public Result<LoginResponse> guestLogin(@Valid @RequestBody GuestLoginRequest request) {
        LoginResponse response = authService.guestLogin(request.getGuestCode());
        return Result.success("Guest login successful", response);
    }

    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        authService.logout(token);
        return Result.success();
    }

    @GetMapping("/me")
    public Result<UserResponse> getCurrentUser(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        UserResponse user = authService.getCurrentUser(token);
        return Result.success(user);
    }
}
