package org.example.springaop.dto;

import lombok.Data;

@Data
public class UserDTO {

    private Long id;
    private String fullName;
    private String username;
    private String role;
    private String accessToken;
}
