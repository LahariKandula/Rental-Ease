package com.rentease.booking.config;

import java.lang.reflect.Method;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RestTemplateConfigTest {

    @Test
    void shouldCreateLoadBalancedRestTemplate() throws Exception {
        RestTemplateConfig config = new RestTemplateConfig();
        Method method = RestTemplateConfig.class.getDeclaredMethod("restTemplate");

        assertNotNull(config.restTemplate());
        assertTrue(method.isAnnotationPresent(LoadBalanced.class));
    }
}
