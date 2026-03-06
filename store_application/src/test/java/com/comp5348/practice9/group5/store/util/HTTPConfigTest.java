package com.comp5348.practice9.group5.store.util;

import org.junit.jupiter.api.Test;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class HTTPConfigTest {

    @Test
    void restTemplateBeanShouldBeCreatedWithHttpComponentsFactory() throws Exception {
        HTTPConfig httpConfig = new HTTPConfig();

        RestTemplate restTemplate = httpConfig.restTemplate();

        assertNotNull(restTemplate);
        assertInstanceOf(HttpComponentsClientHttpRequestFactory.class, restTemplate.getRequestFactory());
    }
}
