package com.example.rikkeistore.controller;

import com.example.rikkeistore.dto.MessageResponse;
import com.example.rikkeistore.dto.PaymentRequest;
import com.example.rikkeistore.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/pay")
    public ResponseEntity<MessageResponse> pay(
            @Valid @RequestBody PaymentRequest request
    ) {
        return ResponseEntity.ok(paymentService.pay(request));
    }
}