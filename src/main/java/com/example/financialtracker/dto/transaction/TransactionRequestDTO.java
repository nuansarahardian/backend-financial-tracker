package com.example.financialtracker.dto.transaction;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

public record TransactionRequestDTO(
        @Schema(description = "Jenis transaksi, contoh: expense atau income")
        String type,

        @Schema(description = "Jumlah uang transaksi")
        Double amount,

        @Schema(description = "Deskripsi transaksi")
        String description,

        @Schema(description = "Tanggal transaksi")
        LocalDate date,

        @Schema(description = "ID kategori yang sudah dibuat user")
        Long categoryId
) {}
