package org.example.springaop.dto;

import lombok.Data;
import lombok.Getter;
import org.example.springaop.model.Role;

@Data
@Getter
public class RegisterRequest {

    private String username;

    private String surname;

    private String name;

    private Role role;

    private String password;

    private String email;


}
