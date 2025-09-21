package com.example.financialtracker.dto.category;

import com.example.financialtracker.dto.transaction.TransactionSimpleDTO;

import java.util.List;

public record CategoryDTO(
        Long id,
        String categoryName,
        List<TransactionSimpleDTO> transactions
) {}
