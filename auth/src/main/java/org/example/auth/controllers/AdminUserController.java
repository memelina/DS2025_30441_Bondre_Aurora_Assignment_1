package org.example.auth.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.example.auth.entities.User;
import org.example.auth.entities.Role;
import org.example.auth.repositories.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/auth/users")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "User Management", description = "API pentru gestionarea utilizatorilor (doar ADMIN)")
@SecurityRequirement(name = "Bearer Authentication")
public class AdminUserController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminUserController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Operation(
            summary = "Listează toți utilizatorii",
            description = "Returnează o listă cu toți utilizatorii sau filtrează după rol"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Listă utilizatori returnată cu succes"),
            @ApiResponse(responseCode = "403", description = "Acces interzis - necesită rol ADMIN")
    })
    @GetMapping
    public ResponseEntity<List<User>> listUsers(
            @Parameter(description = "Filtrează utilizatorii după rol (CLIENT/ADMIN)")
            @RequestParam(value = "role", required = false) Role role) {
        if (role == null) {
            return ResponseEntity.ok(userRepository.findAll());
        }
        return ResponseEntity.ok(userRepository.findAll().stream()
                .filter(u -> u.getRole() == role)
                .toList());
    }

    @Operation(
            summary = "Caută utilizator după username",
            description = "Returnează detaliile unui utilizator pe baza username-ului"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Utilizator găsit"),
            @ApiResponse(responseCode = "404", description = "Utilizator nu a fost găsit")
    })
    @GetMapping("/by-username/{username}")
    public ResponseEntity<User> getByUsername(
            @Parameter(description = "Username-ul utilizatorului căutat")
            @PathVariable String username) {
        Optional<User> user = userRepository.findByUsername(username);
        return user.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Operation(
            summary = "Caută utilizator după ID",
            description = "Returnează detaliile unui utilizator pe baza ID-ului"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Utilizator găsit"),
            @ApiResponse(responseCode = "404", description = "Utilizator nu a fost găsit")
    })
    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(
            @Parameter(description = "ID-ul utilizatorului (UUID)")
            @PathVariable UUID id) {
        Optional<User> user = userRepository.findById(id);
        return user.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    public record CreateUserRequest(
            @Schema(description = "Username-ul noului utilizator", example = "john_doe")
            String username,
            @Schema(description = "Parola utilizatorului", example = "password123")
            String password,
            @Schema(description = "Rolul utilizatorului", example = "CLIENT")
            Role role
    ) { }

    @Operation(
            summary = "Creează un utilizator nou",
            description = "Creează un nou utilizator în sistem cu username, parolă și rol"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Utilizator creat cu succes"),
            @ApiResponse(responseCode = "403", description = "Acces interzis - necesită rol ADMIN")
    })
    @PostMapping
    public ResponseEntity<Void> createUser(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Detaliile utilizatorului de creat",
                    required = true,
                    content = @Content(schema = @Schema(implementation = CreateUserRequest.class))
            )
            @RequestBody CreateUserRequest req) {
        User user = new User();
        user.setUsername(req.username());
        user.setPassword(passwordEncoder.encode(req.password()));
        user.setRole(req.role() != null ? req.role() : Role.CLIENT);
        user = userRepository.save(user);
        return ResponseEntity.created(URI.create("/auth/users/" + user.getId())).build();
    }

    public record UpdateUserRequest(
            @Schema(description = "Noul username (opțional)", example = "john_doe_updated")
            String username,
            @Schema(description = "Noua parolă (opțional)", example = "newpassword123")
            String password,
            @Schema(description = "Noul rol (opțional)", example = "ADMIN")
            Role role
    ) { }

    @Operation(
            summary = "Actualizează un utilizator existent",
            description = "Actualizează username-ul, parola sau rolul unui utilizator existent"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Utilizator actualizat cu succes"),
            @ApiResponse(responseCode = "404", description = "Utilizator nu a fost găsit"),
            @ApiResponse(responseCode = "403", description = "Acces interzis - necesită rol ADMIN")
    })
    @PutMapping("/{id}")
    public ResponseEntity<Void> updateUser(
            @Parameter(description = "ID-ul utilizatorului de actualizat")
            @PathVariable UUID id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Datele actualizate ale utilizatorului",
                    required = true,
                    content = @Content(schema = @Schema(implementation = UpdateUserRequest.class))
            )
            @RequestBody UpdateUserRequest req) {
        Optional<User> optionalUser = userRepository.findById(id);
        if (optionalUser.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        User user = optionalUser.get();

        if (req.username() != null && !req.username().isBlank()) {
            user.setUsername(req.username());
        }

        if (req.password() != null && !req.password().isBlank()) {
            user.setPassword(passwordEncoder.encode(req.password()));
        }

        if (req.role() != null) {
            user.setRole(req.role());
        }

        userRepository.save(user);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Șterge un utilizator",
            description = "Șterge permanent un utilizator din sistem"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Utilizator șters cu succes"),
            @ApiResponse(responseCode = "404", description = "Utilizator nu a fost găsit"),
            @ApiResponse(responseCode = "403", description = "Acces interzis - necesită rol ADMIN")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            @Parameter(description = "ID-ul utilizatorului de șters")
            @PathVariable UUID id) {
        if (!userRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        userRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}