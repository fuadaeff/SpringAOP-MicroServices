package org.example.springaop.service;


import lombok.RequiredArgsConstructor;
import org.example.springaop.dto.LoginRequest;
import org.example.springaop.dto.RegisterRequest;
import org.example.springaop.dto.UserDTO;
import org.example.springaop.model.User;
import org.example.springaop.repository.UserRepository;
import org.example.springaop.security.AuthenticatedUser;
import org.example.springaop.security.JwtUtil;
import org.jspecify.annotations.Nullable;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authManager;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserDTO login(LoginRequest request) {
        try {
            Authentication authentication = authManager.authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
            AuthenticatedUser userDetails = (AuthenticatedUser) authentication.getPrincipal();
            String token = jwtUtil.generateToken(userDetails);
            UserDTO userDTO = new UserDTO();
            userDTO.setId(Long.valueOf(userDetails.getId()));
            userDTO.setUsername(userDetails.getUsername());
            userDTO.setFullName(userDetails.getName() + " " + userDetails.getSurname());
            userDTO.setRole(userDetails.getAuthorities().stream().findFirst().get().getAuthority().replace("ROLE_", ""));
            userDTO.setAccessToken(token);
            return userDTO;
        } catch (AuthenticationException e) {
            throw new AuthenticationException("Invalid username or password") {
                @Override
                public @Nullable Authentication getAuthenticationRequest() {
                    return super.getAuthenticationRequest();
                }
            };
        }
    }

    public void register(RegisterRequest request) {
        userRepository.findByUsername(request.getUsername()).ifPresent(user -> {
            throw new AuthenticationException("Username already in use") {
                @Override
                public @Nullable Authentication getAuthenticationRequest() {
                    return super.getAuthenticationRequest();
                }
            };
        });
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setName(request.getName());
        user.setSurname(request.getSurname());
        user.setRole(request.getRole());
        userRepository.save(user);
    }
}