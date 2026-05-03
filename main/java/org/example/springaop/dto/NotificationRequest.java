package org.example.springaop.dto;

import lombok.Data;

@Data
public class NotificationRequest {

    private String message;

    private String recipient;

    private String type = "EMAIL";
}
