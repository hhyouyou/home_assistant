package com.home.recipe.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class GuestLoginRequest {

    @NotBlank(message = "Guest code cannot be empty")
    @Size(min = 4, max = 8, message = "Guest code must be between 4 and 8 characters")
    private String guestCode;
}
