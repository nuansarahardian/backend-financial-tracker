package com.example.financialtracker.repository;

import com.example.financialtracker.entity.Category;
import com.example.financialtracker.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findByUser(User user);
    Category findByCategoryNameAndUser(String categoryName, User user);

}
