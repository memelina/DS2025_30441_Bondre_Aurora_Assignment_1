package org.example.auth.controllers;

import jakarta.servlet.http.HttpServletResponse;
import org.example.auth.dtos.LoginRequest;
import org.example.auth.dtos.LoginResponse;
import org.example.auth.dtos.RegisterRequest;
import org.example.auth.entities.User;
import org.example.auth.services.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.security.PermitAll;

@RestController
@RequestMapping("/auth")

public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PermitAll
    @PostMapping("/register")
    public ResponseEntity<Void> register(@RequestBody RegisterRequest request) {
        System.out.println("Register request received for: " + request.getUsername());
        authService.register(request); //salveaza parola criptata in baza de date
        return ResponseEntity.ok().build();
    }

    @PermitAll
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        System.out.println("Login request received for: " + request.getUsername());
        String token = authService.login(request); //genereaza si valideaza JWT token
        System.out.println("Token generated: " + (token != null ? "YES" : "NO"));

        LoginResponse response = new LoginResponse(token);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    public ResponseEntity<User> getProfile(HttpServletResponse response) {
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        response.addHeader("X-User-Id", user.getId().toString());
        response.addHeader("X-User-Role", user.getRole().name());
        return ResponseEntity.ok(user);
    }
    // 1. Extrage identitatea utilizatorului din Contextul de Securitate.
    // Datorită filtrului JWT (JwtFilter), acest "Principal" este garantat că este
    // un obiect "User" valid, deoarece tokenul JWT a fost deja verificat.
    // 2. Propagarea Identității (Cea mai importantă etapă de securitate).
    // Aceste headere sunt adăugate în răspunsul către API Gateway (Traefik).
    // Gateway-ul le va citi și le va INJECTA în TOATE cererile
    // trimise ulterior către microserviciile interne (Device, People).
    // Adaugă Rolul utilizatorului (ADMIN/CLIENT). Gateway-ul va folosi acest rol
    // pentru Autorizarea Grosieră (ex: blochează un CLIENT să facă POST /devices).


}