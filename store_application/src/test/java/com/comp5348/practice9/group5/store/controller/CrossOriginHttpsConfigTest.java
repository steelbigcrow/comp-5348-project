package com.comp5348.practice9.group5.store.controller;

import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.CrossOrigin;

import java.lang.reflect.Method;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CrossOriginHttpsConfigTest {
    private static final String EXPECTED_ORIGIN = "https://localhost:3000";
    private static final String FORBIDDEN_ORIGIN = "http://localhost:3000";
    private static final String CONFIG_PLACEHOLDER = "${app.cors.allowed-origin:https://localhost:3000}";

    @Test
    void allTargetControllersShouldUseHttpsLocalhostOrigin() {
        assertControllerOrigins(UserController.class);
        assertControllerOrigins(ProductController.class);
        assertControllerOrigins(PaymentController.class);
        assertControllerOrigins(OrderController.class);
    }

    private void assertControllerOrigins(Class<?> controllerClass) {
        CrossOrigin classCrossOrigin = controllerClass.getAnnotation(CrossOrigin.class);
        assertNotNull(classCrossOrigin, controllerClass.getSimpleName() + " is missing @CrossOrigin");
        assertOrigins(controllerClass.getSimpleName(), classCrossOrigin.origins());

        for (Method method : controllerClass.getDeclaredMethods()) {
            CrossOrigin methodCrossOrigin = method.getAnnotation(CrossOrigin.class);
            if (methodCrossOrigin != null) {
                assertOrigins(controllerClass.getSimpleName() + "#" + method.getName(), methodCrossOrigin.origins());
            }
        }
    }

    private void assertOrigins(String context, String[] origins) {
        assertTrue(
                Arrays.asList(origins).contains(EXPECTED_ORIGIN) || Arrays.asList(origins).contains(CONFIG_PLACEHOLDER),
                context + " must allow HTTPS localhost or use externalized CORS origin configuration"
        );
        assertFalse(Arrays.asList(origins).contains(FORBIDDEN_ORIGIN), context + " must not allow HTTP localhost");
    }
}
