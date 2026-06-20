package com.rentease.payment.config;

import java.lang.reflect.Method;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RestTemplateConfigTest {

    @Test
    void shouldCreateRestTemplates() throws Exception {
        RestTemplateConfig config = new RestTemplateConfig();
        Method loadBalancedMethod = RestTemplateConfig.class.getDeclaredMethod("loadBalancedRestTemplate");

        assertNotNull(config.loadBalancedRestTemplate());
        assertNotNull(config.externalRestTemplate());
        assertTrue(loadBalancedMethod.isAnnotationPresent(LoadBalanced.class));
    }
}
