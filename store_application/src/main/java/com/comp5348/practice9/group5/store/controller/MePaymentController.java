package com.comp5348.practice9.group5.store.controller;

import com.comp5348.practice9.group5.store.dto.PaymentDTO;
import com.comp5348.practice9.group5.store.security.AuthenticatedUserPrincipal;
import com.comp5348.practice9.group5.store.service.PaymentService;
import com.comp5348.practice9.group5.store.util.ServiceResult;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@CrossOrigin(origins = "${app.cors.allowed-origin:https://localhost:3000}", allowCredentials = "true")
@RequestMapping("/store/me/orders/{orderId}/payments")
public class MePaymentController {
    private final PaymentService paymentService;

    public MePaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping("/{paymentId}")
    public ResponseEntity<?> getPaymentInfo(@AuthenticationPrincipal AuthenticatedUserPrincipal principal,
                                            @PathVariable Long orderId,
                                            @PathVariable Long paymentId) {
        ServiceResult<PaymentDTO> result = paymentService.getPaymentInfo(principal.userId(), orderId, paymentId);
        if (!result.isSuccess()) {
            return toErrorResponse(result.getErrorMessage());
        }
        return ResponseEntity.ok(result.getData());
    }

    @PostMapping
    public ResponseEntity<?> createPayment(@AuthenticationPrincipal AuthenticatedUserPrincipal principal,
                                           @PathVariable Long orderId,
                                           @RequestBody CreatePaymentRequest request) {
        if (request.fromAccountId == null || request.address == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "fromAccountId and address are required"));
        }
        ServiceResult<PaymentDTO> result = paymentService.createPayment(principal.userId(), orderId, request.fromAccountId, request.address);
        if (!result.isSuccess()) {
            return toErrorResponse(result.getErrorMessage());
        }
        return ResponseEntity.ok(result.getData());
    }

    @PutMapping("/{paymentId}")
    public ResponseEntity<?> cancelPayment(@AuthenticationPrincipal AuthenticatedUserPrincipal principal,
                                           @PathVariable Long orderId,
                                           @PathVariable Long paymentId) {
        ServiceResult<PaymentDTO> result = paymentService.cancelPayment(principal.userId(), orderId, paymentId);
        if (!result.isSuccess()) {
            return toErrorResponse(result.getErrorMessage());
        }
        return ResponseEntity.ok(result.getData());
    }

    private ResponseEntity<Map<String, String>> toErrorResponse(String message) {
        if ("Forbidden".equals(message)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", message));
        }
        if ("Order not found".equals(message) || "Payment not found".equals(message) || "User not found".equals(message)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", message));
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", message));
    }

    public static class CreatePaymentRequest {
        public Long fromAccountId;
        public String address;
    }
}

