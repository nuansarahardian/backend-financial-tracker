package com.example.financialtracker.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record AuthRegisterRequestDTO(
        @Schema(description = "Nama lengkap user")
        @NotBlank(message = "Name is required")
        String name,

        @Schema(description = "Username unik untuk login")
        @NotBlank(message = "Username is required")
        String username,

        @Schema(description = "Email aktif user")
        @Email(message = "Invalid email format")
        String email,

        @Schema(description = "Password login user")
        @NotBlank(message = "Password is required")
        String password
) {}
