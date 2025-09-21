package com.example.financialtracker.controller;

import com.example.financialtracker.dto.ApiResponse;
import com.example.financialtracker.dto.transaction.TransactionDTO;
import com.example.financialtracker.dto.transaction.TransactionRequestDTO;
import com.example.financialtracker.entity.Transaction;
import com.example.financialtracker.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/transactions")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    // ✅ GET semua transaksi milik user
    @GetMapping
    public ResponseEntity<?> getTransactions(Authentication authentication) {
        List<TransactionDTO> transactions = transactionService.getTransactions(authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("✅ Transactions fetched", transactions));
    }

    // ✅ GET transaksi by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getTransaction(@PathVariable Long id,
                                            Authentication authentication) {
        TransactionDTO transaction = transactionService.getTransactionById(authentication.getName(), id);

        if (transaction == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("❌ Transaction not found or not yours"));
        }

        return ResponseEntity.ok(ApiResponse.success("✅ Transaction fetched", transaction));
    }

    // ✅ GET transaksi berdasarkan kategori
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<?> getTransactionsByCategory(@PathVariable Long categoryId,
                                                       Authentication authentication) {
        List<TransactionDTO> transactions = transactionService.getTransactionsByCategory(authentication.getName(), categoryId);
        return ResponseEntity.ok(ApiResponse.success("✅ Transactions fetched by category", transactions));
    }

    // ✅ POST buat transaksi baru
    @PostMapping
    public ResponseEntity<?> createTransaction(@Valid @RequestBody TransactionRequestDTO dto,
                                               Authentication authentication) {
        TransactionDTO saved = transactionService.addTransaction(
                authentication.getName(),
                dto.type(),
                dto.amount(),
                dto.description(),
                dto.date(),
                dto.categoryId()
        );

        if (saved == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("❌ User not found"));
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("✅ Transaction created", saved));
    }

    // ✅ PUT update transaksi
    @PutMapping("/{id}")
    public ResponseEntity<?> updateTransaction(@PathVariable Long id,
                                               @Valid @RequestBody TransactionRequestDTO dto,
                                               Authentication authentication) {
        TransactionDTO updated = transactionService.updateTransaction(
                authentication.getName(),
                id,
                dto.type(),
                dto.amount(),
                dto.description(),
                dto.date(),
                dto.categoryId()
        );

        if (updated == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("❌ Not allowed or transaction not found"));
        }

        return ResponseEntity.ok(ApiResponse.success("✅ Transaction updated", updated));
    }

    // ✅ DELETE transaksi
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTransaction(@PathVariable Long id,
                                               Authentication authentication) {
        boolean deleted = transactionService.deleteTransaction(authentication.getName(), id);

        if (!deleted) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("❌ Not allowed or transaction not found"));
        }

        return ResponseEntity.ok(ApiResponse.success("✅ Transaction deleted", null));
    }
}
