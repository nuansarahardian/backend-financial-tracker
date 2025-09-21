package com.example.financialtracker.repository;

import com.example.financialtracker.entity.Category;
import com.example.financialtracker.entity.Transaction;
import com.example.financialtracker.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByUser(User user);
    List<Transaction> findByUserAndCategory(User user, Category category);
}
