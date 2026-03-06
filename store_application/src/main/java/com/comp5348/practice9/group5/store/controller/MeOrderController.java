package com.comp5348.practice9.group5.store.controller;

import com.comp5348.practice9.group5.store.dto.OrderDTO;
import com.comp5348.practice9.group5.store.security.AuthenticatedUserPrincipal;
import com.comp5348.practice9.group5.store.service.OrderService;
import com.comp5348.practice9.group5.store.util.ServiceResult;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = "${app.cors.allowed-origin:https://localhost:3000}", allowCredentials = "true")
@RequestMapping("/store/me/orders")
public class MeOrderController {
    private final OrderService orderService;

    public MeOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public ResponseEntity<?> getAllOrdersInfo(@AuthenticationPrincipal AuthenticatedUserPrincipal principal) {
        ServiceResult<List<OrderDTO>> result = orderService.getAllOrdersInfo(principal.userId());
        if (!result.isSuccess()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", result.getErrorMessage()));
        }
        return ResponseEntity.ok(result.getData());
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<?> getOrderInfo(@AuthenticationPrincipal AuthenticatedUserPrincipal principal, @PathVariable Long orderId) {
        ServiceResult<OrderDTO> result = orderService.getOrderInfo(principal.userId(), orderId);
        if (!result.isSuccess()) {
            return toErrorResponse(result.getErrorMessage());
        }
        return ResponseEntity.ok(result.getData());
    }

    @PostMapping
    public ResponseEntity<?> createOrder(@AuthenticationPrincipal AuthenticatedUserPrincipal principal, @RequestBody CreateOrderRequest request) {
        if (request.productId == null || request.quantity <= 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "Invalid request"));
        }
        ServiceResult<OrderDTO> result = orderService.createOrder(principal.userId(), request.productId, request.quantity);
        if (!result.isSuccess()) {
            return toErrorResponse(result.getErrorMessage());
        }
        return ResponseEntity.ok(result.getData());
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
}

