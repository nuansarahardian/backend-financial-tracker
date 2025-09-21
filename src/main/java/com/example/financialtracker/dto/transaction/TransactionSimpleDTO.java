package com.example.financialtracker.dto.transaction;

import java.time.LocalDate;

public record TransactionSimpleDTO(
        Long id,
        String type,
        Double amount,
        String description,
        LocalDate date
) {}
