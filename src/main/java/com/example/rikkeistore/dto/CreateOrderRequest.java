package com.example.rikkeistore.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrderRequest {

    @NotNull(message = "userId không được để trống")
    private Long userId;

    @NotNull(message = "totalAmount không được để trống")
    @Positive(message = "totalAmount phải lớn hơn 0")
    private Double totalAmount;
}