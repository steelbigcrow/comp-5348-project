package com.comp5348.practice9.group5.store.controller;

import com.comp5348.practice9.group5.store.dto.OrderDTO;
import com.comp5348.practice9.group5.store.security.AuthenticatedUserPrincipal;
import com.comp5348.practice9.group5.store.service.OrderService;
import com.comp5348.practice9.group5.store.util.ServiceResult;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = "${app.cors.allowed-origin:https://localhost:3000}")
@RequestMapping("/store/users/{userId}/orders")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public ResponseEntity<?> getAllOrdersInfo(@PathVariable Long userId, @AuthenticationPrincipal AuthenticatedUserPrincipal principal) {
        if (principal == null || principal.userId() != userId) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", "Forbidden"));
        }
        ServiceResult<List<OrderDTO>> result = orderService.getAllOrdersInfo(userId);
        if (!result.isSuccess()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", result.getErrorMessage()));
        }
        return ResponseEntity.ok(result.getData());
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<?> getOrderInfo(@PathVariable Long userId,
                                          @PathVariable Long orderId,
                                          @AuthenticationPrincipal AuthenticatedUserPrincipal principal) {
        if (principal == null || principal.userId() != userId) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", "Forbidden"));
        }
        if (orderId == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "Invalid request"));
        }
        ServiceResult<OrderDTO> result = orderService.getOrderInfo(userId, orderId);
        if (!result.isSuccess()) {
            return toErrorResponse(result.getErrorMessage());
        }
        return ResponseEntity.ok(result.getData());
    }

    @PostMapping
    public ResponseEntity<?> createOrder(@PathVariable Long userId,
                                         @AuthenticationPrincipal AuthenticatedUserPrincipal principal,
                                         @RequestBody CreateOrderRequest request) {
        if (principal == null || principal.userId() != userId) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", "Forbidden"));
        }
        if (request.productId == null || request.quantity <= 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "Invalid request"));
        }
        ServiceResult<OrderDTO> result = orderService.createOrder(userId, request.productId, request.quantity);
        if (!result.isSuccess()) {
            return toErrorResponse(result.getErrorMessage());
        }
        return ResponseEntity.ok(result.getData());
    }

    @PutMapping("/{orderId}")
    public ResponseEntity<?> updateOrder(@PathVariable Long orderId, @RequestBody UpdateOrderRequest request) {
        if (request.deliveryStatus == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "Invalid request"));
        }
        ServiceResult<OrderDTO> result = orderService.updateOrder(orderId, request.deliveryStatus);
        if (!result.isSuccess()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", result.getErrorMessage()));
        }
        return ResponseEntity.ok(Map.of("status", result.getData().getDeliveryStatus().ordinal()));
    }

    private ResponseEntity<Map<String, String>> toErrorResponse(String message) {
        if ("Forbidden".equals(message)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", message));
        }
        if ("Order not found".equals(message) || "Product not found".equals(message) || "User not found".equals(message)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", message));
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", message));
    }

    public static class CreateOrderRequest {
        public Long productId;
        public int quantity;
    }

    public static class UpdateOrderRequest {
        public Integer deliveryStatus;
    }
}

