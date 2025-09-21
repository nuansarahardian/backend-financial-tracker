package com.example.financialtracker.controller;

import com.example.financialtracker.dto.ApiResponse;
import com.example.financialtracker.dto.auth.AuthLoginRequestDTO;
import com.example.financialtracker.dto.auth.AuthRegisterRequestDTO;
import com.example.financialtracker.dto.auth.UserDTO;
import com.example.financialtracker.entity.User;
import com.example.financialtracker.repository.UserRepository;
import com.example.financialtracker.config.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // ✅ REGISTER
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody AuthRegisterRequestDTO dto) {

        if (userRepo.existsByUsername(dto.username())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(ApiResponse.error("❌ Username already exists"));
        }
        if (userRepo.existsByEmail(dto.email())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(ApiResponse.error("❌ Email already exists"));
        }

        User user = new User();
        user.setName(dto.name());
        user.setUsername(dto.username());
        user.setEmail(dto.email());
        user.setPassword(passwordEncoder.encode(dto.password()));

        User savedUser = userRepo.save(user);

        UserDTO responseUser = new UserDTO(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getUsername(),
                savedUser.getEmail()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("✅ User registered successfully", responseUser));
    }

    // ✅ LOGIN
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody AuthLoginRequestDTO dto) {
        User user = userRepo.findByUsername(dto.username());

        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("❌ User not found. Please register first."));
        }

        if (!passwordEncoder.matches(dto.password(), user.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("❌ Invalid password"));
        }

        String token = jwtUtil.generateToken(user.getUsername());

        UserDTO responseUser = new UserDTO(
                user.getId(),
                user.getName(),
                user.getUsername(),
                user.getEmail()
        );

        return ResponseEntity.ok(
                ApiResponse.success("✅ Login successful",
                        Map.of("token", token, "user", responseUser))
        );
    }
}

