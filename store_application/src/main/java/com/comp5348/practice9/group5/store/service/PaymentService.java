package com.comp5348.practice9.group5.store.service;

import com.comp5348.practice9.group5.store.dto.InventoryTransactionDTO;
import com.comp5348.practice9.group5.store.dto.OrderDTO;
import com.comp5348.practice9.group5.store.dto.PaymentDTO;
import com.comp5348.practice9.group5.store.model.DeliveryStatus;
import com.comp5348.practice9.group5.store.model.Order;
import com.comp5348.practice9.group5.store.model.OrderStatus;
import com.comp5348.practice9.group5.store.model.Payment;
import com.comp5348.practice9.group5.store.model.PaymentStatus;
import com.comp5348.practice9.group5.store.model.User;
import com.comp5348.practice9.group5.store.repository.OrderRepository;
import com.comp5348.practice9.group5.store.repository.PaymentRepository;
import com.comp5348.practice9.group5.store.repository.UserRepository;
import com.comp5348.practice9.group5.store.util.BankConfig;
import com.comp5348.practice9.group5.store.util.ServiceResult;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class PaymentService {
    private final PaymentRepository paymentRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final InventoryTransactionService inventoryTransactionService;
    private final RestTemplate restTemplate;
    private final String bankServiceBaseUrl;
    private final String deliveryServiceBaseUrl;

    public PaymentService(UserRepository userRepository,
                          OrderRepository orderRepository,
                          PaymentRepository paymentRepository,
                          InventoryTransactionService inventoryTransactionService,
                          RestTemplate restTemplate,
                          @Value("${services.bank.base-url:https://localhost:8081}") String bankServiceBaseUrl,
                          @Value("${services.delivery.base-url:https://localhost:8082}") String deliveryServiceBaseUrl) {
        this.paymentRepository = paymentRepository;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
        this.inventoryTransactionService = inventoryTransactionService;
        this.restTemplate = restTemplate;
        this.bankServiceBaseUrl = normalizeBaseUrl(bankServiceBaseUrl);
        this.deliveryServiceBaseUrl = normalizeBaseUrl(deliveryServiceBaseUrl);
    }

    private String normalizeBaseUrl(String baseUrl) {
        if (baseUrl.endsWith("/")) {
            return baseUrl.substring(0, baseUrl.length() - 1);
        }
        return baseUrl;
    }

    @Transactional
    public ServiceResult<PaymentDTO> getPaymentInfo(Long userId, Long orderId, Long paymentId) {
        Optional<Payment> optionalPayment = paymentRepository.findById(paymentId);
        if (optionalPayment.isEmpty()) {
            return ServiceResult.failure("Payment not found");
        }

        Payment payment = optionalPayment.get();
        if (payment.getOrder() == null || payment.getOrder().getId() != orderId) {
            return ServiceResult.failure("Payment not found");
        }
        if (payment.getOrder().getUser() == null || payment.getOrder().getUser().getId() != userId) {
            return ServiceResult.failure("Forbidden");
        }

        return ServiceResult.success(new PaymentDTO(payment));
    }

    @Transactional
    public ServiceResult<PaymentDTO> createPayment(Long userId, Long orderId, long fromAccountId, String address) {
        Optional<Order> optionalOrder = orderRepository.findById(orderId);
        Optional<User> optionalUser = userRepository.findById(userId);

        if (optionalOrder.isEmpty()) {
            return ServiceResult.failure("Order not found");
        }
        if (optionalUser.isEmpty()) {
            return ServiceResult.failure("User not found");
        }

        Order order = optionalOrder.get();
        User user = optionalUser.get();
        if (order.getUser() == null) {
            order.setUser(user);
        } else if (order.getUser().getId() != userId) {
            return ServiceResult.failure("Forbidden");
        }

        ServiceResult<PaymentDTO> paymentResult = createTransfer(fromAccountId, order);
        if (!paymentResult.isSuccess()) {
            return paymentResult;
        }

        ServiceResult<OrderDTO> deliveryResult = createDelivery(address, order, user);
        if (!deliveryResult.isSuccess()) {
            Payment payment = paymentRepository.getReferenceById(paymentResult.getData().getId());
            refundTransfer(payment, order);
            order.setOrderStatus(OrderStatus.PENDING);
            order.setDeliveryStatus(DeliveryStatus.EMPTY);
            orderRepository.save(order);
            paymentRepository.delete(payment);
            return ServiceResult.failure(deliveryResult.getErrorMessage());
        }

        return paymentResult;
    }

    public ServiceResult<PaymentDTO> createTransfer(long fromAccountId, Order order) {
        String url = bankServiceBaseUrl + "/bank/customers/0/accounts/" + fromAccountId + "/transaction_records/transfer";
        TransferRequest transferRequest = new TransferRequest(BankConfig.CUSTOMER_ID, BankConfig.ACCOUNT_ID, order.getAmount());
        HttpEntity<TransferRequest> requestEntity = new HttpEntity<>(transferRequest);

        try {
            ResponseEntity<Map<String, Integer>> response = restTemplate.exchange(url, HttpMethod.POST, requestEntity, new ParameterizedTypeReference<>() {});
            if (response.getBody() == null) {
                return ServiceResult.failure("Empty bank response");
            }

            Map<String, Integer> responseBody = response.getBody();
            Payment payment = new Payment(order.getAmount(), PaymentStatus.PAID, order, responseBody.get("id"), fromAccountId);
            paymentRepository.save(payment);
            order.setOrderStatus(OrderStatus.PROCESSING);
            orderRepository.save(order);
            return ServiceResult.success(new PaymentDTO(payment));
        } catch (Exception e) {
            return ServiceResult.failure("Payment failed: " + e.getMessage());
        }
    }

    public ServiceResult<OrderDTO> createDelivery(String address, Order order, User user) {
        String url = deliveryServiceBaseUrl + "/delivery/deliveries";
        DeliveryRequest deliveryRequest = new DeliveryRequest(order.getId(), order.getQuantity(), address, user.getEmail());
        HttpEntity<DeliveryRequest> requestEntity = new HttpEntity<>(deliveryRequest);

        try {
            ResponseEntity<Map<String, Integer>> response = restTemplate.exchange(url, HttpMethod.POST, requestEntity, new ParameterizedTypeReference<>() {});
            if (response.getBody() == null) {
                return ServiceResult.failure("Wrong delivery response");
            }
            order.setDeliveryStatus(DeliveryStatus.SETUP);
            orderRepository.save(order);
            return ServiceResult.success(new OrderDTO(order));
        } catch (Exception e) {
            return ServiceResult.failure("Delivery failed");
        }
    }

    @Transactional
    public ServiceResult<PaymentDTO> cancelPayment(Long userId, Long orderId, Long paymentId) {
        Optional<Payment> optionalPayment = paymentRepository.findById(paymentId);
        Optional<Order> optionalOrder = orderRepository.findById(orderId);

        if (optionalPayment.isEmpty()) {
            return ServiceResult.failure("Payment not found");
        }
        if (optionalOrder.isEmpty()) {
            return ServiceResult.failure("Order not found");
        }

        Payment payment = optionalPayment.get();
        Order order = optionalOrder.get();
        User user = order.getUser();
        if (payment.getOrder() == null || payment.getOrder().getId() != orderId) {
            return ServiceResult.failure("Payment not found");
        }
        if (user == null) {
            return ServiceResult.failure("Forbidden");
        }
        if (user.getId() != userId) {
            return ServiceResult.failure("Forbidden");
        }
        if (order.getDeliveryStatus().ordinal() != 1) {
            return ServiceResult.failure("Order is not refundable");
        }

        ServiceResult<OrderDTO> deliveryResult = cancelDelivery(order);
        if (!deliveryResult.isSuccess()) {
            return ServiceResult.failure(deliveryResult.getErrorMessage());
        }

        ServiceResult<List<InventoryTransactionDTO>> inventoryTransactionResult = inventoryTransactionService.restoreInventories(order.getId());
        if (!inventoryTransactionResult.isSuccess()) {
            return ServiceResult.failure(inventoryTransactionResult.getErrorMessage());
        }

        ServiceResult<PaymentDTO> refundResult = refundTransfer(payment, order);
        if (!refundResult.isSuccess()) {
            return ServiceResult.failure(refundResult.getErrorMessage());
        }

        return refundResult;
    }

    public ServiceResult<OrderDTO> cancelDelivery(Order order) {
        String url = deliveryServiceBaseUrl + "/delivery/deliveries";
        CancelDeliveryRequest cancelDeliveryRequest = new CancelDeliveryRequest(order.getId());
        HttpEntity<CancelDeliveryRequest> requestEntity = new HttpEntity<>(cancelDeliveryRequest);
        try {
            ResponseEntity<Map<String, Integer>> response = restTemplate.exchange(url, HttpMethod.PUT, requestEntity, new ParameterizedTypeReference<>() {});
            if (response.getBody() == null) {
                return ServiceResult.failure("Wrong delivery response");
            }
            order.setDeliveryStatus(DeliveryStatus.CANCELLED);
            order.setOrderStatus(OrderStatus.CANCELLED);
            orderRepository.save(order);
            return ServiceResult.success(new OrderDTO(order));
        } catch (Exception e) {
            return ServiceResult.failure("Cancel delivery failed");
        }
    }

    public ServiceResult<PaymentDTO> refundTransfer(Payment payment, Order order) {
        String url = bankServiceBaseUrl + "/bank/customers/0/accounts/" + BankConfig.ACCOUNT_ID + "/transaction_records/transfer";
        TransferRequest transferRequest = new TransferRequest(0L, payment.getFromAccountId(), order.getAmount());
        HttpEntity<TransferRequest> requestEntity = new HttpEntity<>(transferRequest);

        try {
            ResponseEntity<Map<String, Integer>> response = restTemplate.exchange(url, HttpMethod.POST, requestEntity, new ParameterizedTypeReference<>() {});
            if (response.getBody() == null) {
                return ServiceResult.failure("Wrong bank response");
            }
            Map<String, Integer> responseBody = response.getBody();
            payment.setPaymentStatus(PaymentStatus.REFUNDED);
            payment.setTransactionRecordId(responseBody.get("id"));
            paymentRepository.save(payment);
            order.setOrderStatus(OrderStatus.REFUNDED);
            orderRepository.save(order);
            return ServiceResult.success(new PaymentDTO(payment));
        } catch (Exception e) {
            return ServiceResult.failure("Payment failed");
        }
    }

    public static class TransferRequest {
        public long toCustomerId;
        public long toAccountId;
        public double amount;

        public TransferRequest(Long toCustomerId, Long toAccountId, double amount) {
            this.toCustomerId = toCustomerId;
            this.toAccountId = toAccountId;
            this.amount = amount;
        }
    }

    public static class DeliveryRequest {
        public long orderId;
        public int quantity;
        public String address;
        public String email;

        public DeliveryRequest(long orderId, int quantity, String address, String email) {
            this.orderId = orderId;
            this.quantity = quantity;
            this.address = address;
            this.email = email;
        }
    }

    public static class CancelDeliveryRequest {
        public long orderId;

        public CancelDeliveryRequest(long orderId) {
            this.orderId = orderId;
        }
    }
}
