package com.ridelink.account.service;

import java.time.Instant;
import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.ridelink.account.dto.AuthResponse;
import com.ridelink.account.dto.LoginRequest;
import com.ridelink.account.dto.RegisterRequest;
import com.ridelink.account.dto.UpdateProfileRequest;
import com.ridelink.account.dto.UserResponse;
import com.ridelink.account.model.User;
import com.ridelink.account.repository.UserRepository;
import com.ridelink.account.security.JwtService;

@Service
public class AccountService {

    private final UserRepository repo;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;

    public AccountService(UserRepository repo, PasswordEncoder encoder, JwtService jwtService) {
        this.repo = repo;
        this.encoder = encoder;
        this.jwtService = jwtService;
    }

    public AuthResponse register(RegisterRequest req) {
        if (repo.existsByEmail(req.getEmail())) {
            throw new IllegalArgumentException("Email already registered");
        }
        User.Role role;
        try {
            role = User.Role.valueOf(req.getRole().toUpperCase());
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid role. Use PASSENGER or DRIVER");
        }
        if (role == User.Role.ADMIN) {
            throw new IllegalArgumentException("Cannot self-register as ADMIN");
        }

        User u = new User();
        u.setEmail(req.getEmail().toLowerCase());
        u.setPassword(encoder.encode(req.getPassword()));
        u.setFullName(req.getFullName());
        u.setPhone(req.getPhone());
        u.setRole(role);
        u.setStatus(User.AccountStatus.ACTIVE);
        repo.save(u);

        String token = jwtService.generateToken(u.getId(), u.getEmail(), u.getRole().name());
        return new AuthResponse(token, u.getId(), u.getEmail(), u.getRole().name());
    }

    public AuthResponse login(LoginRequest req) {
        User u = repo.findByEmail(req.getEmail().toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
        if (!encoder.matches(req.getPassword(), u.getPassword())) {
            throw new IllegalArgumentException("Invalid credentials");
        }
        if (u.getStatus() != User.AccountStatus.ACTIVE) {
            throw new IllegalStateException("Account is " + u.getStatus());
        }
        String token = jwtService.generateToken(u.getId(), u.getEmail(), u.getRole().name());
        return new AuthResponse(token, u.getId(), u.getEmail(), u.getRole().name());
    }

    public UserResponse getProfile(String userId) {
        User u = repo.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return UserResponse.from(u);
    }

    public UserResponse updateProfile(String userId, UpdateProfileRequest req) {
        User u = repo.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (req.getFullName() != null) u.setFullName(req.getFullName());
        if (req.getPhone() != null) u.setPhone(req.getPhone());
        u.setUpdatedAt(Instant.now());
        repo.save(u);
        return UserResponse.from(u);
    }

    public UserResponse updateStatus(String userId, String status) {
        User u = repo.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        try {
            u.setStatus(User.AccountStatus.valueOf(status.toUpperCase()));
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid status");
        }
        u.setUpdatedAt(Instant.now());
        repo.save(u);
        return UserResponse.from(u);
    }

    public List<UserResponse> listAll() {
        return repo.findAll().stream().map(UserResponse::from).toList();
    }

    // Internal endpoint for other services
    public UserResponse getById(String id) {
        return UserResponse.from(repo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found")));
    }
}