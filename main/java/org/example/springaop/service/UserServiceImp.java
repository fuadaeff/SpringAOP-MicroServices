package org.example.springaop.service;

import lombok.RequiredArgsConstructor;
import org.example.springaop.model.User;
import org.example.springaop.repository.UserRepository;
import org.example.springaop.security.AuthenticatedUser;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;

import static java.lang.String.valueOf;

@Service
@RequiredArgsConstructor
public class UserServiceImp implements UserService {
    private final UserRepository userRepository;

    @Transactional
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("Username or password is incorrect"));
        AuthenticatedUser authenticatedUser = new AuthenticatedUser();
        authenticatedUser.setId(Long.valueOf(String.valueOf(user.getId())));
        authenticatedUser.setName(user.getName());
        authenticatedUser.setSurname(user.getSurname());
        authenticatedUser.setUsername(user.getUsername());
        authenticatedUser.setName(user.getName());
        authenticatedUser.setSurname(user.getSurname());
        authenticatedUser.setRoles(Collections.singletonList(user.getRole().name()));
        authenticatedUser.setPassword(user.getPassword());
        return authenticatedUser;
    }
}

