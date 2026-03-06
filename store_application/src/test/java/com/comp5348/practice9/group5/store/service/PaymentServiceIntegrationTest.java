package com.comp5348.practice9.group5.store.service;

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
import com.comp5348.practice9.group5.store.util.ServiceResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.ExpectedCount.once;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

@ExtendWith(MockitoExtension.class)
class PaymentServiceIntegrationTest {

    @Mock
    private PaymentRepository paymentRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private OrderRepository orderRepository;
    @Mock
    private InventoryTransactionService inventoryTransactionService;

    private PaymentService paymentService;
    private MockRestServiceServer server;

    @BeforeEach
    void setUp() {
        RestTemplate restTemplate = new RestTemplate();
        paymentService = new PaymentService(
                userRepository,
                orderRepository,
                paymentRepository,
                inventoryTransactionService,
                restTemplate,
                "https://localhost:8081",
                "https://localhost:8082"
        );
        server = MockRestServiceServer.createServer(restTemplate);
    }

    @Test
    void createPaymentShouldSucceedThroughBankAndDeliveryHttpsChain() {
        Order order = newOrder();
        User user = new User("first", "last", "user@test.com", "hash");
        user.setId(1L);
        order.setUser(user);

        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> {
            Payment payment = invocation.getArgument(0);
            if (payment.getId() == 0L) {
                payment.setId(100L);
            }
            return payment;
        });

        server.expect(once(), requestTo("https://localhost:8081/bank/customers/0/accounts/55/transaction_records/transfer"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("{\"id\":700}", MediaType.APPLICATION_JSON));
        server.expect(once(), requestTo("https://localhost:8082/delivery/deliveries"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("{\"id\":801}", MediaType.APPLICATION_JSON));

        ServiceResult<PaymentDTO> result = paymentService.createPayment(1L, 10L, 55L, "88 test street");

        assertTrue(result.isSuccess());
        assertNotNull(result.getData());
        assertEquals(PaymentStatus.PAID, result.getData().getPaymentStatus());
        assertEquals(OrderStatus.PROCESSING, order.getOrderStatus());
        assertEquals(DeliveryStatus.SETUP, order.getDeliveryStatus());
        verify(paymentRepository, never()).delete(any(Payment.class));
        server.verify();
    }

    @Test
    void createPaymentShouldRefundAndRollbackWhenDeliveryCreationFails() {
        Order order = newOrder();
        User user = new User("first", "last", "user@test.com", "hash");
        user.setId(1L);
        order.setUser(user);
        AtomicReference<Payment> savedPaymentRef = new AtomicReference<>();

        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> {
            Payment payment = invocation.getArgument(0);
            if (payment.getId() == 0L) {
                payment.setId(100L);
                savedPaymentRef.set(payment);
            }
            return payment;
        });
        when(paymentRepository.getReferenceById(100L)).thenAnswer(invocation -> savedPaymentRef.get());

        server.expect(once(), requestTo("https://localhost:8081/bank/customers/0/accounts/55/transaction_records/transfer"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("{\"id\":700}", MediaType.APPLICATION_JSON));
        server.expect(once(), requestTo("https://localhost:8082/delivery/deliveries"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR));
        server.expect(once(), requestTo("https://localhost:8081/bank/customers/0/accounts/1/transaction_records/transfer"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("{\"id\":900}", MediaType.APPLICATION_JSON));

        ServiceResult<PaymentDTO> result = paymentService.createPayment(1L, 10L, 55L, "88 test street");

        assertFalse(result.isSuccess());
        assertEquals("Delivery failed", result.getErrorMessage());
        assertEquals(OrderStatus.PENDING, order.getOrderStatus());
        assertEquals(DeliveryStatus.EMPTY, order.getDeliveryStatus());

        ArgumentCaptor<Payment> deletedPaymentCaptor = ArgumentCaptor.forClass(Payment.class);
        verify(paymentRepository).delete(deletedPaymentCaptor.capture());
        verify(paymentRepository).getReferenceById(eq(100L));
        assertEquals(PaymentStatus.REFUNDED, deletedPaymentCaptor.getValue().getPaymentStatus());
        assertEquals(900L, deletedPaymentCaptor.getValue().getTransactionRecordId());
        server.verify();
    }

    private Order newOrder() {
        Order order = new Order();
        order.setId(10L);
        order.setAmount(120.0);
        order.setOrderStatus(OrderStatus.PENDING);
        order.setDeliveryStatus(DeliveryStatus.EMPTY);
        return order;
    }
}
