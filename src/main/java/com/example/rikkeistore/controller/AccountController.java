package com.example.rikkeistore.controller;

import com.example.rikkeistore.dto.CreateAccountRequest;
import com.example.rikkeistore.entity.UserAccount;
import com.example.rikkeistore.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    public ResponseEntity<UserAccount> createAccount(
            @Valid @RequestBody CreateAccountRequest request
    ) {
        return ResponseEntity.ok(accountService.createAccount(request));
    }
}