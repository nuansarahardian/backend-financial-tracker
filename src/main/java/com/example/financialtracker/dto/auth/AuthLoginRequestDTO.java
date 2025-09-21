package com.example.financialtracker.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record AuthLoginRequestDTO(
        @Schema(description = "Username yang terdaftar")
        @NotBlank(message = "Username is required")
        String username,

        @Schema(description = "Password user")
        @NotBlank(message = "Password is required")
        String password
) {}
