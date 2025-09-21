package com.example.financialtracker.dto.category;

import io.swagger.v3.oas.annotations.media.Schema;

public record CategoryRequestDTO(
        @Schema(description = "Nama kategori, contoh: Food")
        String categoryName
) {}
