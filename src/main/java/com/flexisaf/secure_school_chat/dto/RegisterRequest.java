package com.flexisaf.secure_school_chat.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
    @NotBlank(message="Username is required")
    @Size(min=5, max=50, message="Username must be 5-50 characters")
    String username,

    @NotBlank(message="Email is required")
    @Email(message="Invalid email format")
    String email,

    @NotBlank(message="Password is required")
    @Size(min=5, max=50, message="Username must be 5-50 characters")
    String password
){}