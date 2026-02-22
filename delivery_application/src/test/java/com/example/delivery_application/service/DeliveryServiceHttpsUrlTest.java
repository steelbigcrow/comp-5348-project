package com.example.delivery_application.service;

import com.example.delivery_application.model.DeliveryStatus;
import com.example.delivery_application.repository.DeliveryRepository;
import com.example.delivery_application.util.ServiceResult;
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
import static org.springframework.test.web.client.ExpectedCount.once;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

@ExtendWith(MockitoExtension.class)
class DeliveryServiceHttpsUrlTest {

    @Mock
    private DeliveryRepository deliveryRepository;

    private DeliveryService deliveryService;
    private MockRestServiceServer server;

    @BeforeEach
    void setUp() {
        RestTemplate restTemplate = new RestTemplate();
        deliveryService = new DeliveryService(
                deliveryRepository,
                restTemplate,
                "https://localhost:8080",
                "https://localhost:8083"
        );
        server = MockRestServiceServer.createServer(restTemplate);
    }

    @Test
    void updateOrderShouldCallStoreWithHttps() {
        server.expect(once(), requestTo("https://localhost:8080/store/users/-1/orders/77"))
                .andExpect(method(HttpMethod.PUT))
                .andRespond(withSuccess("{\"status\":2}", MediaType.APPLICATION_JSON));

        ServiceResult<DeliveryStatus> result = deliveryService.updateOrder(77L, DeliveryStatus.PICKUP);

        assertTrue(result.isSuccess());
        assertEquals(DeliveryStatus.PICKUP, result.getData());
        server.verify();
    }

    @Test
    void createEmailShouldCallEmailServiceWithHttps() {
        server.expect(once(), requestTo("https://localhost:8083/email/emails"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("{\"status\":3}", MediaType.APPLICATION_JSON));

        ServiceResult<DeliveryStatus> result = deliveryService.createEmail(
                10,
                "test@example.com",
                DeliveryStatus.DELIVERING.ordinal(),
                "88 test street",
                "none"
        );

        assertTrue(result.isSuccess());
        assertEquals(DeliveryStatus.DELIVERING, result.getData());
        server.verify();
    }
}
