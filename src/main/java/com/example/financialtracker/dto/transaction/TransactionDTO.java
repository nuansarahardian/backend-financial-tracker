package com.example.financialtracker.dto.transaction;

import com.example.financialtracker.dto.category.CategorySimpleDTO;

import java.time.LocalDate;

public record TransactionDTO(
        Long id,
        String type,
        Double amount,
        String description,
        LocalDate date,
        CategorySimpleDTO category

) {}
