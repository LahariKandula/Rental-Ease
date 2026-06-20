package com.rentease.registry;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ServiceRegistryApplicationTest {

    @Test
    void shouldHaveExpectedAnnotations() {
        assertTrue(ServiceRegistryApplication.class.isAnnotationPresent(SpringBootApplication.class));
        assertTrue(ServiceRegistryApplication.class.isAnnotationPresent(EnableEurekaServer.class));
    }
}
