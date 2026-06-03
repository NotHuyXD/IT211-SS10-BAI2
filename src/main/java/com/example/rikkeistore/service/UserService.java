package com.example.rikkeistore.service;

import com.example.rikkeistore.dto.CreateUserRequest;
import com.example.rikkeistore.entity.User;
import com.example.rikkeistore.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User createUser(CreateUserRequest request) {
        log.info("Bắt đầu tạo user. username={}, email={}",
                request.getUsername(), request.getEmail());

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());

        User savedUser = userRepository.save(user);

        log.info("Tạo user thành công. userId={}, username={}",
                savedUser.getId(), savedUser.getUsername());

        return savedUser;
    }
}