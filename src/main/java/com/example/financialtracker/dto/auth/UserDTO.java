package com.example.financialtracker.dto.auth;

public record UserDTO(
        Long id,
        String name,
        String username,
        String email
) {}
