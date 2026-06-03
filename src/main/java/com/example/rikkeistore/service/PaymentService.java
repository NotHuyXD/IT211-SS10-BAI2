package com.example.rikkeistore.service;

import com.example.rikkeistore.dto.MessageResponse;
import com.example.rikkeistore.dto.PaymentRequest;
import com.example.rikkeistore.entity.OrderEntity;
import com.example.rikkeistore.entity.UserAccount;
import com.example.rikkeistore.exception.BusinessException;
import com.example.rikkeistore.exception.ResourceNotFoundException;
import com.example.rikkeistore.repository.OrderRepository;
import com.example.rikkeistore.repository.UserAccountRepository;
import com.example.rikkeistore.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class PaymentService {

    private final UserRepository userRepository;
    private final UserAccountRepository userAccountRepository;
    private final OrderRepository orderRepository;

    public PaymentService(
            UserRepository userRepository,
            UserAccountRepository userAccountRepository,
            OrderRepository orderRepository
    ) {
        this.userRepository = userRepository;
        this.userAccountRepository = userAccountRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional
    public MessageResponse pay(PaymentRequest request) {
        log.info("Bắt đầu xử lý thanh toán. orderId={}, userId={}, amount={}",
                request.getOrderId(), request.getUserId(), request.getAmount());

        try {
            if (Double.compare(request.getAmount(), 9999.0) == 0) {
                throw new RuntimeException("Đứt kết nối DB");
            }

            if (!userRepository.existsById(request.getUserId())) {
                log.warn("Thanh toán thất bại. Không tìm thấy userId={}", request.getUserId());
                throw new ResourceNotFoundException(
                        "Không tìm thấy user có id = " + request.getUserId()
                );
            }

            OrderEntity order = orderRepository.findById(request.getOrderId())
                    .orElseThrow(() -> {
                        log.warn("Thanh toán thất bại. Không tìm thấy orderId={}", request.getOrderId());
                        return new ResourceNotFoundException(
                                "Không tìm thấy order có id = " + request.getOrderId()
                        );
                    });

            UserAccount account = userAccountRepository.findByUserId(request.getUserId())
                    .orElseThrow(() -> {
                        log.warn("Thanh toán thất bại. User chưa có tài khoản thanh toán. userId={}",
                                request.getUserId());
                        return new ResourceNotFoundException(
                                "User chưa có tài khoản thanh toán. userId = " + request.getUserId()
                        );
                    });

            if (!order.getUser().getId().equals(request.getUserId())) {
                log.warn("Thanh toán thất bại. Order không thuộc về user. orderId={}, orderOwnerId={}, payerId={}",
                        order.getId(), order.getUser().getId(), request.getUserId());

                throw new BusinessException("Bạn không được thanh toán đơn hàng của người khác.");
            }

            if ("PAID".equalsIgnoreCase(order.getStatus())) {
                log.warn("Thanh toán thất bại. Order đã PAID trước đó. orderId={}, userId={}",
                        order.getId(), request.getUserId());

                throw new BusinessException("Đơn hàng đã được thanh toán, không thể thanh toán lại.");
            }

            if (account.getBalance() < request.getAmount()) {
                log.warn("Thanh toán thất bại. Tài khoản không đủ tiền. userId={}, balance={}, amount={}",
                        request.getUserId(), account.getBalance(), request.getAmount());

                throw new BusinessException("Tài khoản không đủ tiền để thanh toán.");
            }

            account.setBalance(account.getBalance() - request.getAmount());
            order.setStatus("PAID");

            userAccountRepository.save(account);
            orderRepository.save(order);

            log.info("Thanh toán thành công. orderId={}, userId={}, paidAmount={}, remainingBalance={}, orderStatus={}",
                    order.getId(),
                    request.getUserId(),
                    request.getAmount(),
                    account.getBalance(),
                    order.getStatus());

            return new MessageResponse("Thanh toán thành công.");

        } catch (ResourceNotFoundException | BusinessException e) {
            throw e;

        } catch (Exception e) {
            log.error("Lỗi hệ thống trong quá trình thanh toán. orderId={}, userId={}, amount={}",
                    request.getOrderId(), request.getUserId(), request.getAmount(), e);

            throw e;
        }
    }
}