package com.example.rikkeistore.service;

import com.example.rikkeistore.dto.CreateOrderRequest;
import com.example.rikkeistore.entity.OrderEntity;
import com.example.rikkeistore.entity.User;
import com.example.rikkeistore.exception.ResourceNotFoundException;
import com.example.rikkeistore.repository.OrderRepository;
import com.example.rikkeistore.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class OrderService {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    public OrderService(
            UserRepository userRepository,
            OrderRepository orderRepository
    ) {
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    public OrderEntity createOrder(CreateOrderRequest request) {
        log.info("Bắt đầu tạo đơn hàng. userId={}, totalAmount={}",
                request.getUserId(), request.getTotalAmount());

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> {
                    log.warn("Tạo đơn hàng thất bại. Không tìm thấy userId={}", request.getUserId());
                    return new ResourceNotFoundException(
                            "Không tìm thấy user có id = " + request.getUserId()
                    );
                });

        OrderEntity order = new OrderEntity();
        order.setUser(user);
        order.setTotalAmount(request.getTotalAmount());
        order.setStatus("PENDING");

        OrderEntity savedOrder = orderRepository.save(order);

        log.info("Tạo đơn hàng thành công. orderId={}, userId={}, totalAmount={}, status={}",
                savedOrder.getId(),
                savedOrder.getUser().getId(),
                savedOrder.getTotalAmount(),
                savedOrder.getStatus());

        return savedOrder;
    }
}