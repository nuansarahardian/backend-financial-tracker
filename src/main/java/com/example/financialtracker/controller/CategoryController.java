package com.example.financialtracker.controller;

import com.example.financialtracker.dto.ApiResponse;
import com.example.financialtracker.dto.category.CategoryDTO;
import com.example.financialtracker.dto.category.CategoryRequestDTO;
import com.example.financialtracker.entity.Category;
import com.example.financialtracker.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/categories")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    // ✅ GET all categories
    @GetMapping
    public ResponseEntity<?> getAllCategories(Authentication authentication) {
        List<CategoryDTO> categories = categoryService.getCategories(authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("✅ Categories fetched", categories));
    }

    // ✅ POST create new category
    @PostMapping
    public ResponseEntity<?> createCategory(@Valid @RequestBody CategoryRequestDTO dto,
                                            Authentication authentication) {
        CategoryDTO saved = categoryService.addCategory(authentication.getName(), dto.categoryName());

        if (saved == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("❌ User not found"));
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("✅ Category created", saved));
    }

    // ✅ PUT update category
    @PutMapping("/{id}")
    public ResponseEntity<?> updateCategory(@PathVariable Long id,
                                            @Valid @RequestBody CategoryRequestDTO dto,
                                            Authentication authentication) {
        CategoryDTO updated = categoryService.updateCategory(authentication.getName(), id, dto.categoryName());

        if (updated == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("❌ Not allowed or category not found"));
        }

        return ResponseEntity.ok(ApiResponse.success("✅ Category updated", updated));
    }

    // ✅ DELETE category
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCategory(@PathVariable Long id,
                                            Authentication authentication) {
        boolean deleted = categoryService.deleteCategory(authentication.getName(), id);

        if (!deleted) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(ApiResponse.error("❌ Not allowed or category not found"));
        }

        return ResponseEntity.ok(ApiResponse.success("✅ Category deleted", null));
    }
}
