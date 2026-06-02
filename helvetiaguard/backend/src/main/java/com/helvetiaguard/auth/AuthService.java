package com.helvetiaguard.auth;

import com.helvetiaguard.exception.ConflictException;
import com.helvetiaguard.security.JwtService;
import com.helvetiaguard.user.User;
import com.helvetiaguard.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public AuthDto.TokenResponse register(AuthDto.RegisterRequest req) {
        if (userRepository.existsByEmail(req.email())) {
            throw new ConflictException("Email already registered: " + req.email());
        }
        User.Role role = req.role() != null ? req.role() : User.Role.ANALYST;
        User user = User.builder()
            .email(req.email())
            .passwordHash(passwordEncoder.encode(req.password()))
            .role(role)
            .build();
        User saved = userRepository.save(user);
        String token = jwtService.generateToken(saved);
        return new AuthDto.TokenResponse(token, saved.getEmail(), saved.getRole().name());
    }

    @Transactional(readOnly = true)
    public AuthDto.TokenResponse login(AuthDto.LoginRequest req) {
        User user = userRepository.findByEmail(req.email())
            .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));
        if (!passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid credentials");
        }
        String token = jwtService.generateToken(user);
        return new AuthDto.TokenResponse(token, user.getEmail(), user.getRole().name());
    }
}
