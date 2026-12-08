package com.example.sarudatemarket.auth;

import com.example.sarudatemarket.dto.LoginRequest;
import com.example.sarudatemarket.dto.LoginResponse;
import com.example.sarudatemarket.dto.RegisterRequest;
import com.example.sarudatemarket.dto.User;
import com.example.sarudatemarket.exception.UserRegistrationException;
import com.example.sarudatemarket.repository.UserRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthenticationService {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthenticationService(AuthenticationManager authenticationManager,
                                 JwtService jwtService,
                                 UserRepository userRepository,
                                 PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public LoginResponse authenticate(LoginRequest request) {
        if (request == null || isBlank(request.getEmail()) || isBlank(request.getPassword())) {
            throw new IllegalArgumentException("Email and password must not be empty");
        }

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        LoginResponse response = new LoginResponse();
        response.setToken(jwtService.generateToken(request.getEmail()));
        return response;
    }

    public LoginResponse register(RegisterRequest request) {
        if (request == null || isBlank(request.getUsername())
                || isBlank(request.getEmail()) || isBlank(request.getPassword())) {
            throw new UserRegistrationException("Username, email and password must not be empty");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        try {
            userRepository.insertUser(user);
        } catch (DuplicateKeyException e) {
            throw new UserRegistrationException("Email is already registered");
        }

        LoginResponse response = new LoginResponse();
        response.setToken(jwtService.generateToken(request.getEmail()));
        return response;
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}