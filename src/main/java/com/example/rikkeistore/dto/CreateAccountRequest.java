package com.example.rikkeistore.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateAccountRequest {

    @NotNull(message = "userId không được để trống")
    private Long userId;

    @NotNull(message = "balance không được để trống")
    @PositiveOrZero(message = "balance phải lớn hơn hoặc bằng 0")
    private Double balance;
}