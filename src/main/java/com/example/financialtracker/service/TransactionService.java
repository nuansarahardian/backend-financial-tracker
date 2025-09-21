package com.example.financialtracker.service;

import com.example.financialtracker.dto.category.CategorySimpleDTO;
import com.example.financialtracker.dto.transaction.TransactionDTO;
import com.example.financialtracker.entity.Category;
import com.example.financialtracker.entity.Transaction;
import com.example.financialtracker.entity.User;
import com.example.financialtracker.repository.CategoryRepository;
import com.example.financialtracker.repository.TransactionRepository;
import com.example.financialtracker.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@Slf4j
public class TransactionService {
    private final TransactionRepository transactionRepo;
    private final UserRepository userRepo;
    private final CategoryRepository categoryRepo;

    public TransactionService(TransactionRepository transactionRepo,
                              UserRepository userRepo,
                              CategoryRepository categoryRepo) {
        this.transactionRepo = transactionRepo;
        this.userRepo = userRepo;
        this.categoryRepo = categoryRepo;
    }

    // ✅ Get all transactions for a user
    public List<TransactionDTO> getTransactions(String username) {
        log.info("Fetching all transactions for user '{}'", username);
        User user = userRepo.findByUsername(username);
        if (user == null) {
            log.warn("User '{}' not found while fetching transactions", username);
            return List.of();
        }
        List<TransactionDTO> transactions = transactionRepo.findByUser(user)
                .stream()
                .map(this::toTransactionDTO)
                .toList();
        log.info("Fetched {} transactions for user '{}'", transactions.size(), username);
        return transactions;
    }

    // ✅ Get transactions by category
    public List<TransactionDTO> getTransactionsByCategory(String username, Long categoryId) {
        log.info("Fetching transactions for user '{}' by category id {}", username, categoryId);
        User user = userRepo.findByUsername(username);
        if (user == null) {
            log.warn("User '{}' not found while fetching transactions by category", username);
            return List.of();
        }

        Category category = categoryRepo.findById(categoryId).orElse(null);
        if (category == null || !category.getUser().getId().equals(user.getId())) {
            log.warn("Category id {} not found or not owned by user '{}'", categoryId, username);
            return List.of();
        }

        List<TransactionDTO> transactions = transactionRepo.findByUserAndCategory(user, category)
                .stream()
                .map(this::toTransactionDTO)
                .toList();
        log.info("Fetched {} transactions in category '{}' for user '{}'",
                transactions.size(), category.getCategoryName(), username);
        return transactions;
    }

    // ✅ Get single transaction
    public TransactionDTO getTransactionById(String username, Long id) {
        log.info("Fetching transaction id {} for user '{}'", id, username);
        User user = userRepo.findByUsername(username);
        if (user == null) {
            log.error("User '{}' not found while fetching transaction id {}", username, id);
            return null;
        }

        Transaction transaction = transactionRepo.findById(id).orElse(null);
        if (transaction == null || !transaction.getUser().getId().equals(user.getId())) {
            log.warn("Transaction id {} not found or not owned by user '{}'", id, username);
            return null;
        }

        log.info("Transaction id {} fetched successfully for user '{}'", id, username);
        return toTransactionDTO(transaction);
    }

    // ✅ Add transaction
    public TransactionDTO addTransaction(String username,
                                         String type,
                                         Double amount,
                                         String description,
                                         LocalDate date,
                                         Long categoryId) {
        log.info("User '{}' adding transaction: type={}, amount={}, categoryId={}",
                username, type, amount, categoryId);

        User user = userRepo.findByUsername(username);
        if (user == null) {
            log.error("Add transaction failed: user '{}' not found", username);
            return null;
        }

        Category category = categoryRepo.findById(categoryId).orElse(null);
        if (category == null || !category.getUser().getId().equals(user.getId())) {
            log.error("Invalid category {} for user '{}'", categoryId, username);
            throw new IllegalArgumentException("Invalid category for this user");
        }

        Transaction t = new Transaction();
        t.setUser(user);
        t.setCategory(category);
        t.setType(type);
        t.setAmount(amount != null ? amount : 0.0);
        t.setDescription(description != null ? description : "No Description");
        t.setDate(date != null ? date : LocalDate.now());

        Transaction saved = transactionRepo.save(t);
        log.info("Transaction id {} created successfully for user '{}'", saved.getId(), username);

        return toTransactionDTO(saved);
    }

    // ✅ Update transaction
    public TransactionDTO updateTransaction(String username,
                                            Long id,
                                            String type,
                                            Double amount,
                                            String description,
                                            LocalDate date,
                                            Long categoryId) {
        log.info("User '{}' updating transaction id {}", username, id);

        User user = userRepo.findByUsername(username);
        if (user == null) {
            log.error("Update transaction failed: user '{}' not found", username);
            return null;
        }

        Transaction transaction = transactionRepo.findById(id).orElse(null);
        if (transaction == null || !transaction.getUser().getId().equals(user.getId())) {
            log.warn("Update failed: transaction id {} not found or not owned by user '{}'", id, username);
            return null;
        }

        transaction.setType(type);
        transaction.setAmount(amount != null ? amount : transaction.getAmount());
        transaction.setDescription(
                (description == null || description.isEmpty())
                        ? transaction.getDescription()
                        : description
        );
        transaction.setDate(date != null ? date : transaction.getDate());

        if (categoryId != null) {
            Category category = categoryRepo.findById(categoryId).orElse(null);
            if (category != null && category.getUser().getId().equals(user.getId())) {
                transaction.setCategory(category);
                log.info("Transaction id {} category updated to id {}", id, categoryId);
            }
        }

        Transaction updated = transactionRepo.save(transaction);
        log.info("Transaction id {} updated successfully for user '{}'", id, username);

        return toTransactionDTO(updated);
    }

    // ✅ Delete transaction
    public boolean deleteTransaction(String username, Long id) {
        log.info("User '{}' deleting transaction id {}", username, id);

        User user = userRepo.findByUsername(username);
        if (user == null) {
            log.error("Delete failed: user '{}' not found", username);
            return false;
        }

        Transaction transaction = transactionRepo.findById(id).orElse(null);
        if (transaction == null || !transaction.getUser().getId().equals(user.getId())) {
            log.warn("Delete failed: transaction id {} not found or not owned by user '{}'", id, username);
            return false;
        }

        transactionRepo.delete(transaction);
        log.info("Transaction id {} deleted successfully by user '{}'", id, username);
        return true;
    }

    // 🔹 Mapper Entity → DTO
    private TransactionDTO toTransactionDTO(Transaction t) {
        return new TransactionDTO(
                t.getId(),
                t.getType(),
                t.getAmount(),
                t.getDescription(),
                t.getDate(),
                new CategorySimpleDTO(
                        t.getCategory().getId(),
                        t.getCategory().getCategoryName()
                )
        );
    }
}
