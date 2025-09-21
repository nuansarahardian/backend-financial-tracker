package com.example.financialtracker.service;

import com.example.financialtracker.dto.category.CategoryDTO;
import com.example.financialtracker.dto.transaction.TransactionSimpleDTO;
import com.example.financialtracker.entity.Category;
import com.example.financialtracker.entity.User;
import com.example.financialtracker.repository.CategoryRepository;
import com.example.financialtracker.repository.TransactionRepository;
import com.example.financialtracker.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class CategoryService {
    private final CategoryRepository categoryRepo;
    private final TransactionRepository transactionRepo;
    private final UserRepository userRepo;

    public CategoryService(CategoryRepository categoryRepo,
                           TransactionRepository transactionRepo,
                           UserRepository userRepo) {
        this.categoryRepo = categoryRepo;
        this.transactionRepo = transactionRepo;
        this.userRepo = userRepo;
    }

    // ✅ Ambil categories tapi return DTO
    public List<CategoryDTO> getCategories(String username) {
        log.info("Fetching categories for user '{}'", username);
        User user = userRepo.findByUsername(username);

        if (user == null) {
            log.warn("User '{}' not found when fetching categories", username);
            return List.of();
        }

        List<CategoryDTO> categories = categoryRepo.findByUser(user)
                .stream()
                .map(this::toCategoryDTO)
                .toList();

        log.info("Fetched {} categories for user '{}'", categories.size(), username);
        return categories;
    }

    public CategoryDTO addCategory(String username, String categoryName) {
        log.info("User '{}' is adding new category '{}'", username, categoryName);
        User user = userRepo.findByUsername(username);

        if (user == null) {
            log.error("Add category failed: user '{}' not found", username);
            return null;
        }

        Category category = new Category();
        category.setUser(user);
        category.setCategoryName(categoryName != null ? categoryName : "Other");

        Category saved = categoryRepo.save(category);
        log.info("Category '{}' created with id {} for user '{}'",
                saved.getCategoryName(), saved.getId(), username);

        return toCategoryDTO(saved);
    }

    public CategoryDTO updateCategory(String username, Long id, String categoryName) {
        log.info("User '{}' updating category id {} with new name '{}'",
                username, id, categoryName);
        User user = userRepo.findByUsername(username);

        if (user == null) {
            log.error("Update failed: user '{}' not found", username);
            return null;
        }

        Category category = categoryRepo.findById(id).orElse(null);
        if (category == null || !category.getUser().getId().equals(user.getId())) {
            log.warn("Update failed: category id {} not found or not owned by user '{}'",
                    id, username);
            return null;
        }

        category.setCategoryName(categoryName);
        Category updated = categoryRepo.save(category);
        log.info("Category id {} updated to '{}' for user '{}'",
                id, updated.getCategoryName(), username);

        return toCategoryDTO(updated);
    }

    // ✅ Delete category
    public boolean deleteCategory(String username, Long id) {
        log.info("User '{}' is deleting category id {}", username, id);
        User user = userRepo.findByUsername(username);

        if (user == null) {
            log.error("Delete failed: user '{}' not found", username);
            return false;
        }

        Category category = categoryRepo.findById(id).orElse(null);
        if (category == null || !category.getUser().getId().equals(user.getId())) {
            log.warn("Delete failed: category id {} not found or not owned by user '{}'",
                    id, username);
            return false;
        }

        categoryRepo.delete(category);
        log.info("Category id {} deleted by user '{}'", id, username);
        return true;
    }

    // 🔹 Helper
    private CategoryDTO toCategoryDTO(Category category) {
        List<TransactionSimpleDTO> transactions = category.getTransactions()
                .stream()
                .map(t -> new TransactionSimpleDTO(
                        t.getId(),
                        t.getType(),
                        t.getAmount(),
                        t.getDescription(),
                        t.getDate()
                ))
                .toList();

        return new CategoryDTO(
                category.getId(),
                category.getCategoryName(),
                transactions
        );
    }
}
