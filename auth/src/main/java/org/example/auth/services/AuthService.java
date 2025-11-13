package org.example.auth.services;

import org.example.auth.dtos.LoginRequest;
import org.example.auth.dtos.RegisterRequest;
import org.example.auth.entities.Role;
import org.example.auth.entities.User;
import org.example.auth.events.UserRegisteredEvent;
import org.example.auth.repositories.UserRepository;
import org.example.auth.utils.JwtUtils;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final KafkaTemplate<String, UserRegisteredEvent> kafkaTemplate;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtils jwtUtils, KafkaTemplate<String, UserRegisteredEvent> kafkaTemplate) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtils = jwtUtils;
        this.kafkaTemplate = kafkaTemplate;
    }

    public void register(RegisterRequest request) {
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        // Folosim rolul din cerere dacă este prezent, altfel CLIENT
        user.setRole(request.getRole() != null ? request.getRole() : Role.CLIENT);

        user = userRepository.save(user);

        // Publish event to Kafka
        try {
            UserRegisteredEvent event = new UserRegisteredEvent(user.getId(), user.getUsername(), user.getRole());
            kafkaTemplate.send("user-registered", event);
        } catch (Exception e) {
            System.err.println("Failed to publish user registration event: " + e.getMessage());
        }
    }

    public User createByAdmin(RegisterRequest request) {
        // Admin-only create user with specified role
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());
        user = userRepository.save(user);
        try {
            UserRegisteredEvent event = new UserRegisteredEvent(user.getId(), user.getUsername(), user.getRole());
            kafkaTemplate.send("user-registered", event);
        } catch (Exception e) {
            System.err.println("Failed to publish user registration event (admin-create): " + e.getMessage());
        }
        return user;
    }

    public String login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid password");
        }
        return jwtUtils.generateToken(user);
    }

    /*
     * Utilizează passwordEncoder.matches() pentru a compara parola furnizată de utilizator (text clar) cu hash-ul stocat în baza de date.
     * Nu decriptează hash-ul; criptează parola primită și compară cele două hash-uri.
     * Dacă hash-urile nu se potrivesc, aruncă o excepție ("Invalid password").
     */
}
