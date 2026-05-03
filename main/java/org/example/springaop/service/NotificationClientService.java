package org.example.springaop.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.springaop.dto.NotificationRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationClientService {

    private final RestTemplate restTemplate;

    @Value("${notification.service.url}")
    private String notificationServiceUrl;


    public ResponseEntity<String> sendNotification(NotificationRequest request) {
        String token = extractTokenFromCurrentRequest();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        if (token != null) {
            headers.set(HttpHeaders.AUTHORIZATION, "Bearer " + token);
            log.debug("Forwarding Authorization header to notification service");
        } else {
            log.warn("No JWT token found in current request; sending without Authorization header");
        }

        HttpEntity<NotificationRequest> entity = new HttpEntity<>(request, headers);

        String url = notificationServiceUrl + "/api/notifications";
        log.info("Sending notification to {} for recipient: {}", url, request.getRecipient());

        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    url, HttpMethod.POST, entity, String.class);
            log.info("Notification sent successfully. Response status: {}", response.getStatusCode());
            return response;
        } catch (Exception e) {
            log.error("Failed to send notification to notification service: {}", e.getMessage());
            throw new RuntimeException("Failed to send notification: " + e.getMessage(), e);
        }
    }

    private String extractTokenFromCurrentRequest() {
        try {
            ServletRequestAttributes attrs =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                HttpServletRequest request = attrs.getRequest();
                String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
                if (authHeader != null && authHeader.startsWith("Bearer ")) {
                    return authHeader.substring(7);
                }
            }
        } catch (Exception e) {
            log.error("Error extracting token from request: {}", e.getMessage());
        }
        return null;
    }
}