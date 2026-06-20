package com.rentease.booking.client;

import com.rentease.booking.dto.UserInfoResponse;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class UserClient {

    private static final Logger LOGGER = Logger.getLogger(UserClient.class.getName());

    @Autowired
    @Qualifier("loadBalancedRestTemplate")
    private RestTemplate restTemplate;

    @Autowired
    @Qualifier("externalRestTemplate")
    private RestTemplate externalRestTemplate;

    @Value("${user.service.local-url:http://localhost:8082}")
    private String userServiceLocalUrl;

    public Optional<UserInfoResponse> getUser(Long userId) {
        if (userId == null) {
            return Optional.empty();
        }
        try {
            return Optional.ofNullable(restTemplate.getForObject(
                    "http://USER-SERVICE/users/internal/" + userId, UserInfoResponse.class));
        } catch (Exception ex) {
            try {
                return Optional.ofNullable(externalRestTemplate.getForObject(
                        userServiceLocalUrl + "/users/internal/" + userId,
                        UserInfoResponse.class));
            } catch (Exception fallbackEx) {
                LOGGER.log(Level.WARNING, "User lookup failed: {0}", fallbackEx.getMessage());
                return Optional.empty();
            }
        }
    }
}
