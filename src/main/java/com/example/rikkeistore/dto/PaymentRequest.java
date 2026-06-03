package com.example.rikkeistore.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PaymentRequest {

    @NotNull(message = "orderId không được để trống")
    private Long orderId;

    @NotNull(message = "userId không được để trống")
    private Long userId;

    @NotNull(message = "amount không được để trống")
    @Positive(message = "amount phải lớn hơn 0")
    private Double amount;
}