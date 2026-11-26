package com.ridelink.account;

import com.ridelink.account.dto.RegisterRequest;
import com.ridelink.account.repository.UserRepository;
import com.ridelink.account.security.JwtService;
import com.ridelink.account.service.AccountService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@SpringBootTest
class AccountServiceTest {

    @Autowired AccountService service;
    @MockBean UserRepository repo;
    @MockBean PasswordEncoder encoder;
    @MockBean JwtService jwtService;

    @Test
    void duplicateEmail_shouldThrow() {
        when(repo.existsByEmail("a@b.com")).thenReturn(true);
        RegisterRequest r = new RegisterRequest();
        r.setEmail("a@b.com");
        r.setPassword("secret123");
        r.setFullName("X");
        r.setPhone("123");
        r.setRole("PASSENGER");

        assertThatThrownBy(() -> service.register(r))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("already registered");
    }
}