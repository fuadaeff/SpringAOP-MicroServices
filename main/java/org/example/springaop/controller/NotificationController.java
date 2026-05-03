package org.example.springaop.controller;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.springaop.dto.NotificationRequest;
import org.example.springaop.service.NotificationClientService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/main")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationClientService notificationClientService;


    @PostMapping("/send-notification")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<String> sendNotification(@RequestBody NotificationRequest request) {
        log.info("Request to send notification to recipient: {}", request.getRecipient());
        ResponseEntity<String> response = notificationClientService.sendNotification(request);
        return ResponseEntity.ok("Notification dispatched. Downstream status: " + response.getStatusCode());
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Main service is running");
    }
}