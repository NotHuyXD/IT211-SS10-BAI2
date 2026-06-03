package com.example.rikkeistore.service;

import com.example.rikkeistore.dto.CreateAccountRequest;
import com.example.rikkeistore.entity.User;
import com.example.rikkeistore.entity.UserAccount;
import com.example.rikkeistore.exception.ResourceNotFoundException;
import com.example.rikkeistore.repository.UserAccountRepository;
import com.example.rikkeistore.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class AccountService {

    private final UserRepository userRepository;
    private final UserAccountRepository userAccountRepository;

    public AccountService(
            UserRepository userRepository,
            UserAccountRepository userAccountRepository
    ) {
        this.userRepository = userRepository;
        this.userAccountRepository = userAccountRepository;
    }

    public UserAccount createAccount(CreateAccountRequest request) {
        log.info("Bắt đầu tạo tài khoản thanh toán. userId={}, balance={}",
                request.getUserId(), request.getBalance());

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> {
                    log.warn("Tạo tài khoản thất bại. Không tìm thấy userId={}", request.getUserId());
                    return new ResourceNotFoundException(
                            "Không tìm thấy user có id = " + request.getUserId()
                    );
                });

        UserAccount account = new UserAccount();
        account.setUser(user);
        account.setBalance(request.getBalance());

        UserAccount savedAccount = userAccountRepository.save(account);

        log.info("Tạo tài khoản thanh toán thành công. accountId={}, userId={}, balance={}",
                savedAccount.getId(),
                savedAccount.getUser().getId(),
                savedAccount.getBalance());

        return savedAccount;
    }
}