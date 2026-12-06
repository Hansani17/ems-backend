package com.ems.service;

import com.ems.dto.*;
import com.ems.entity.*;
import com.ems.exception.BadRequestException;
import com.ems.repository.UserRepository;
import com.ems.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    public AuthResponse register(RegisterRequest req) {
        String email = req.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email))
            throw new BadRequestException("Email already registered");

        User user = new User();
        user.setFullName(req.fullName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(req.password()));
        user.setRole(Role.EMPLOYEE); // client ගෙන් role ගන්නේ නෑ
        userRepository.save(user);

        return new AuthResponse(jwtUtil.generateToken(user.getEmail(), user.getRole().name()),
                UserResponse.from(user));
    }

    public AuthResponse login(LoginRequest req) {
        String email = req.email().trim().toLowerCase();
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, req.password()));
        User user = userRepository.findByEmail(email).orElseThrow();
        return new AuthResponse(jwtUtil.generateToken(user.getEmail(), user.getRole().name()),
                UserResponse.from(user));
    }

    public UserResponse me(String email) {
        return UserResponse.from(userRepository.findByEmail(email).orElseThrow());
    }
}
