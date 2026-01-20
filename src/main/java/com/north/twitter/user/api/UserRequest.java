package com.north.twitter.user.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRequest(
    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 20, message = "Username must be between 3 and 20 characters")
    String username,

    @NotBlank(message = "Display name is required")
    @Size(max = 50, message = "Display name must be less than 50 characters")
    String displayName,

    @Size(max = 160, message = "Bio must be less than 160 characters")
    String bio,

    @Size(min = 6, message = "Password must be at least 6 characters")
    String password
) {}
