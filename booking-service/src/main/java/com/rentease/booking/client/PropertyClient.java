package com.rentease.booking.client;

import com.rentease.booking.dto.PropertyInfoResponse;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

@Component
public class PropertyClient {

    @Autowired
    @Qualifier("loadBalancedRestTemplate")
    private RestTemplate restTemplate;

    @Autowired
    @Qualifier("externalRestTemplate")
    private RestTemplate externalRestTemplate;

    @Value("${property.service.local-url:http://localhost:8083}")
    private String propertyServiceLocalUrl;

    public PropertyInfoResponse getProperty(Long propertyId) {
        try {
            return restTemplate.getForObject(
                    "http://PROPERTY-SERVICE/properties/internal/" + propertyId,
                    PropertyInfoResponse.class);
        } catch (Exception ex) {
            try {
                return externalRestTemplate.getForObject(
                        propertyServiceLocalUrl + "/properties/internal/" + propertyId,
                        PropertyInfoResponse.class);
            } catch (Exception fallbackEx) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                        "Property information is unavailable");
            }
        }
    }

    public PropertyInfoResponse getPropertyByTitle(String propertyTitle) {
        try {
            return restTemplate.getForObject(
                    "http://PROPERTY-SERVICE/properties/internal/lookup?title="
                            + URLEncoder.encode(propertyTitle, StandardCharsets.UTF_8),
                    PropertyInfoResponse.class);
        } catch (Exception ex) {
            try {
                return externalRestTemplate.getForObject(
                        propertyServiceLocalUrl + "/properties/internal/lookup?title="
                                + URLEncoder.encode(propertyTitle, StandardCharsets.UTF_8),
                        PropertyInfoResponse.class);
            } catch (Exception fallbackEx) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                        "Property information is unavailable");
            }
        }
    }

    public void updateBookingStatus(Long propertyId, boolean booked, Long bookingId, Long bookedByUserId) {
        String body = "{\"booked\":" + booked
                + ",\"bookingId\":" + (bookingId == null ? "null" : bookingId)
                + ",\"bookedByUserId\":" + (bookedByUserId == null ? "null" : bookedByUserId)
                + "}";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        try {
            restTemplate.exchange(
                    "http://PROPERTY-SERVICE/properties/internal/" + propertyId + "/booking-status",
                    HttpMethod.PUT,
                    new HttpEntity<>(body, headers),
                    PropertyInfoResponse.class);
        } catch (Exception ex) {
            try {
                externalRestTemplate.exchange(
                        propertyServiceLocalUrl + "/properties/internal/" + propertyId + "/booking-status",
                        HttpMethod.PUT,
                        new HttpEntity<>(body, headers),
                        PropertyInfoResponse.class);
            } catch (Exception fallbackEx) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                        "Property booking status could not be updated");
            }
        }
    }
}
