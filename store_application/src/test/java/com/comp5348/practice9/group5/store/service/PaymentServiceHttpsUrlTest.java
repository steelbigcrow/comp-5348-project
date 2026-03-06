package com.comp5348.practice9.group5.store.service;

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
import com.comp5348.practice9.group5.store.util.ServiceResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.ExpectedCount.once;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

@ExtendWith(MockitoExtension.class)
class PaymentServiceHttpsUrlTest {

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
    void createTransferShouldCallBankWithHttps() {
        Order order = newOrder();
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        server.expect(once(), requestTo("https://localhost:8081/bank/customers/0/accounts/88/transaction_records/transfer"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("{\"id\":101}", MediaType.APPLICATION_JSON));

        ServiceResult<PaymentDTO> result = paymentService.createTransfer(88L, order);

        assertTrue(result.isSuccess());
        assertEquals(OrderStatus.PROCESSING, order.getOrderStatus());
        server.verify();
    }

    @Test
    void createDeliveryShouldCallDeliveryServiceWithHttps() {
        Order order = newOrder();
        User user = new User("first", "last", "user@test.com", "passwordHash");
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        server.expect(once(), requestTo("https://localhost:8082/delivery/deliveries"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("{\"id\":501}", MediaType.APPLICATION_JSON));

        ServiceResult<OrderDTO> result = paymentService.createDelivery("88 test street", order, user);

        assertTrue(result.isSuccess());
        assertEquals(DeliveryStatus.SETUP, order.getDeliveryStatus());
        server.verify();
    }

    @Test
    void cancelDeliveryShouldCallDeliveryServiceWithHttps() {
        Order order = newOrder();
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        server.expect(once(), requestTo("https://localhost:8082/delivery/deliveries"))
                .andExpect(method(HttpMethod.PUT))
                .andRespond(withSuccess("{\"id\":999}", MediaType.APPLICATION_JSON));

        ServiceResult<OrderDTO> result = paymentService.cancelDelivery(order);

        assertTrue(result.isSuccess());
        assertEquals(OrderStatus.CANCELLED, order.getOrderStatus());
        assertEquals(DeliveryStatus.CANCELLED, order.getDeliveryStatus());
        server.verify();
    }

    @Test
    void refundTransferShouldCallBankWithHttps() {
        Order order = newOrder();
        Payment payment = new Payment(order.getAmount(), PaymentStatus.PAID, order, 77L, 88L);
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        server.expect(once(), requestTo("https://localhost:8081/bank/customers/0/accounts/1/transaction_records/transfer"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("{\"id\":202}", MediaType.APPLICATION_JSON));

        ServiceResult<PaymentDTO> result = paymentService.refundTransfer(payment, order);

        assertTrue(result.isSuccess());
        assertEquals(PaymentStatus.REFUNDED, payment.getPaymentStatus());
        assertEquals(OrderStatus.REFUNDED, order.getOrderStatus());
        assertEquals(202L, payment.getTransactionRecordId());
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
