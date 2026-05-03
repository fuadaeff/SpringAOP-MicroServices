package org.example.springaop.controller;


import lombok.RequiredArgsConstructor;
import org.example.springaop.dto.LoginRequest;
import org.example.springaop.dto.RegisterRequest;
import org.example.springaop.dto.UserDTO;
import org.example.springaop.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("login")
    public UserDTO login(@RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("register")
    @ResponseStatus(HttpStatus.CREATED)
    public void register(@RequestBody RegisterRequest request) {
        authService.register(request);
    }
}
