package com.rentease.payment.service;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.net.URLEncoder;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Service
public class PaymentGatewayService {

    @Autowired
    @Qualifier("externalRestTemplate")
    private RestTemplate externalRestTemplate;

    @Value("${payment.gateway.provider:SIMULATION}")
    private String gatewayProvider;

    @Value("${payment.gateway.currency:inr}")
    private String defaultCurrency;

    @Value("${payment.gateway.public-base-url:http://localhost:8085}")
    private String publicBaseUrl;

    @Value("${payment.gateway.stripe.secret-key:}")
    private String stripeSecretKey;

    @Value("${payment.gateway.stripe.webhook-secret:}")
    private String stripeWebhookSecret;

    @Value("${payment.gateway.razorpay.key-id:}")
    private String razorpayKeyId;

    @Value("${payment.gateway.razorpay.key-secret:}")
    private String razorpayKeySecret;

    @Value("${payment.gateway.razorpay.webhook-secret:}")
    private String razorpayWebhookSecret;

    public GatewayInitResult initializePayment(String transactionId, BigDecimal amount, String requestedCurrency,
                                               Long bookingId, Long userId, String email) {
        String currency = normalizeCurrency(requestedCurrency);
        String provider = gatewayProvider.toUpperCase();

        if ("STRIPE".equals(provider) && !stripeSecretKey.isBlank()) {
            return createStripeIntent(transactionId, amount, currency, bookingId, userId, email);
        }

        if ("RAZORPAY".equals(provider) && !razorpayKeyId.isBlank() && !razorpayKeySecret.isBlank()) {
            return createRazorpayOrder(transactionId, amount, currency, bookingId, userId, email);
        }

        GatewayInitResult result = new GatewayInitResult();
        result.setGatewayProvider("SIMULATION");
        result.setProviderReference("SIM-" + transactionId);
        result.setCheckoutUrl(publicBaseUrl + "/payments/transaction/" + transactionId);
        result.setClientSecret("simulated-secret-" + transactionId);
        result.setStatus("SUCCESS");
        result.setCurrency(currency.toUpperCase());
        return result;
    }

    public boolean verifyStripeSignature(String payload, String signatureHeader) {
        if (stripeWebhookSecret == null || stripeWebhookSecret.isBlank() || signatureHeader == null || signatureHeader.isBlank()) {
            return false;
        }

        String timestamp = null;
        String expectedSignature = null;

        for (String part : signatureHeader.split(",")) {
            String[] pieces = part.split("=", 2);
            if (pieces.length == 2) {
                if ("t".equals(pieces[0])) {
                    timestamp = pieces[1];
                } else if ("v1".equals(pieces[0])) {
                    expectedSignature = pieces[1];
                }
            }
        }

        if (timestamp == null || expectedSignature == null) {
            return false;
        }

        String signedPayload = timestamp + "." + payload;
        String calculated = hmacSha256Hex(signedPayload, stripeWebhookSecret);
        return calculated.equalsIgnoreCase(expectedSignature);
    }

    public boolean verifyRazorpaySignature(String payload, String signatureHeader) {
        if (razorpayWebhookSecret == null || razorpayWebhookSecret.isBlank() || signatureHeader == null || signatureHeader.isBlank()) {
            return false;
        }
        return hmacSha256Hex(payload, razorpayWebhookSecret).equalsIgnoreCase(signatureHeader);
    }

    public boolean verifyRazorpayCheckoutSignature(String orderId, String paymentId, String signature) {
        if (razorpayKeySecret == null || razorpayKeySecret.isBlank()
                || orderId == null || orderId.isBlank()
                || paymentId == null || paymentId.isBlank()
                || signature == null || signature.isBlank()) {
            return false;
        }
        return hmacSha256Hex(orderId + "|" + paymentId, razorpayKeySecret).equalsIgnoreCase(signature);
    }

    private GatewayInitResult createStripeIntent(String transactionId, BigDecimal amount, String currency,
                                                 Long bookingId, Long userId, String email) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        headers.setBasicAuth(stripeSecretKey, "");

        Map<String, String> form = new LinkedHashMap<>();
        form.put("amount", convertAmountToMinor(amount).toString());
        form.put("currency", currency);
        form.put("metadata[transactionId]", transactionId);
        form.put("metadata[bookingId]", String.valueOf(bookingId));
        form.put("metadata[userId]", String.valueOf(userId));
        form.put("metadata[email]", email);
        form.put("automatic_payment_methods[enabled]", "true");

        ResponseEntity<Map> response = externalRestTemplate.exchange(
                "https://api.stripe.com/v1/payment_intents",
                HttpMethod.POST,
                new HttpEntity<>(toFormBody(form), headers),
                Map.class);

        Map<String, Object> body = response.getBody();
        GatewayInitResult result = new GatewayInitResult();
        result.setGatewayProvider("STRIPE");
        result.setProviderReference(String.valueOf(body.get("id")));
        result.setClientSecret(String.valueOf(body.get("client_secret")));
        result.setStatus(convertStripeStatus(String.valueOf(body.get("status"))));
        result.setCurrency(currency.toUpperCase());
        return result;
    }

    private GatewayInitResult createRazorpayOrder(String transactionId, BigDecimal amount, String currency,
                                                  Long bookingId, Long userId, String email) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        String authValue = Base64.getEncoder().encodeToString((razorpayKeyId + ":" + razorpayKeySecret)
                .getBytes(StandardCharsets.UTF_8));
        headers.set(HttpHeaders.AUTHORIZATION, "Basic " + authValue);

        Map<String, Object> notes = new LinkedHashMap<>();
        notes.put("transactionId", transactionId);
        notes.put("bookingId", bookingId);
        notes.put("userId", userId);
        notes.put("email", email);

        Map<String, Object> request = new LinkedHashMap<>();
        request.put("amount", convertAmountToMinor(amount));
        request.put("currency", currency.toUpperCase());
        request.put("receipt", transactionId);
        request.put("notes", notes);

        ResponseEntity<Map> response;
        try {
            response = externalRestTemplate.exchange(
                    "https://api.razorpay.com/v1/orders",
                    HttpMethod.POST,
                    new HttpEntity<>(request, headers),
                    Map.class);
        } catch (RestClientException ex) {
            return createSimulationFallback(transactionId, currency);
        }

        Map<String, Object> body = response.getBody();
        GatewayInitResult result = new GatewayInitResult();
        result.setGatewayProvider("RAZORPAY");
        result.setProviderReference(String.valueOf(body.get("id")));
        result.setStatus(convertRazorpayStatus(String.valueOf(body.get("status"))));
        result.setCheckoutUrl("https://checkout.razorpay.com/v1/checkout.js");
        result.setClientSecret(razorpayKeyId);
        result.setCurrency(currency.toUpperCase());
        return result;
    }

    private GatewayInitResult createSimulationFallback(String transactionId, String currency) {
        GatewayInitResult result = new GatewayInitResult();
        result.setGatewayProvider("SIMULATION");
        result.setProviderReference("SIM-" + transactionId);
        result.setStatus("SUCCESS");
        result.setCheckoutUrl(publicBaseUrl + "/payments/transaction/" + transactionId);
        result.setClientSecret("simulated-secret-" + transactionId);
        result.setCurrency(currency.toUpperCase());
        return result;
    }

    private String toFormBody(Map<String, String> values) {
        StringBuilder builder = new StringBuilder();
        for (Map.Entry<String, String> entry : values.entrySet()) {
            if (builder.length() > 0) {
                builder.append("&");
            }
            builder.append(URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8))
                    .append("=")
                    .append(URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8));
        }
        return builder.toString();
    }

    private Long convertAmountToMinor(BigDecimal amount) {
        return amount.multiply(BigDecimal.valueOf(100)).longValue();
    }

    private String normalizeCurrency(String requestedCurrency) {
        if (requestedCurrency == null || requestedCurrency.isBlank()) {
            return defaultCurrency;
        }
        return requestedCurrency.toLowerCase();
    }

    private String convertStripeStatus(String stripeStatus) {
        return switch (stripeStatus) {
            case "succeeded" -> "SUCCESS";
            case "processing" -> "PROCESSING";
            case "requires_payment_method", "canceled" -> "FAILED";
            default -> "INITIATED";
        };
    }

    private String convertRazorpayStatus(String razorpayStatus) {
        return "paid".equalsIgnoreCase(razorpayStatus) ? "SUCCESS" : "INITIATED";
    }

    private String hmacSha256Hex(String payload, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] bytes = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder();
            for (byte value : bytes) {
                builder.append(String.format("%02x", value));
            }
            return builder.toString();
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to verify payment signature", ex);
        }
    }

    public static class GatewayInitResult {
        private String gatewayProvider;
        private String providerReference;
        private String checkoutUrl;
        private String clientSecret;
        private String status;
        private String currency;

        public String getGatewayProvider() {
            return gatewayProvider;
        }

        public void setGatewayProvider(String gatewayProvider) {
            this.gatewayProvider = gatewayProvider;
        }

        public String getProviderReference() {
            return providerReference;
        }

        public void setProviderReference(String providerReference) {
            this.providerReference = providerReference;
        }

        public String getCheckoutUrl() {
            return checkoutUrl;
        }

        public void setCheckoutUrl(String checkoutUrl) {
            this.checkoutUrl = checkoutUrl;
        }

        public String getClientSecret() {
            return clientSecret;
        }

        public void setClientSecret(String clientSecret) {
            this.clientSecret = clientSecret;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public String getCurrency() {
            return currency;
        }

        public void setCurrency(String currency) {
            this.currency = currency;
        }
    }
}
