package com.example.demo.controllers;

import com.example.demo.dtos.PersonDTO;
import com.example.demo.dtos.PersonDetailsDTO;
import com.example.demo.services.PersonService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/people")
@Validated
public class PersonController {

    private final PersonService personService;

    public PersonController(PersonService personService) {
        this.personService = personService;
    }

    /**
     * GET /people - ADMIN: toate persoanele; CLIENT: doar propria persoană (listă cu 1)
     */
    @GetMapping
    public ResponseEntity<List<PersonDTO>> getPeople(HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        String userIdStr = (String) request.getAttribute("userId");
        if ("ADMIN".equals(role)) {
            return ResponseEntity.ok(personService.findPersons());
        }
        if (userIdStr == null) {
            return ResponseEntity.status(401).build();
        }
        try {
            UUID userId = UUID.fromString(userIdStr);
            PersonDetailsDTO personDetails = personService.findPersonByUserId(userId);
            PersonDTO personDTO = new PersonDTO(
                    personDetails.getId(),
                    personDetails.getUserId(),
                    personDetails.getName(),
                    personDetails.getAge(),
                    personDetails.getUsername()
            );
            return ResponseEntity.ok(List.of(personDTO));
        } catch (Exception e) {
            return ResponseEntity.ok(List.of());
        }
    }


    /**
     * Creare (POST): Doar ADMIN.
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> create(@Valid @RequestBody PersonDetailsDTO person) {
        UUID id = personService.insert(person);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(id)
                .toUri();
        return ResponseEntity.created(location).build();
    }

    /**
     * Citire detaliată (GET /{id}):
     * - ADMIN: Poate vedea orice persoană.
     * - CLIENT: Poate vedea detaliile DOAR pentru propria persoană.
     */
    @GetMapping("/{id}")
    public ResponseEntity<PersonDetailsDTO> getPerson(@PathVariable UUID id, HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        String userIdStr = (String) request.getAttribute("userId");

        PersonDetailsDTO person = personService.findPersonById(id);

        if ("CLIENT".equals(role) && userIdStr != null) {
            // Verifică dacă persoana cerută aparține clientului autentificat
            UUID currentUserId = UUID.fromString(userIdStr);
            if (person.getUserId() == null || !person.getUserId().equals(currentUserId)) {
                return ResponseEntity.status(403).build(); // Forbidden
            }
        }
        // Returnează detaliile (pentru Admin sau pentru propriul Client)
        return ResponseEntity.ok(person);
    }

    /**
     * Actualizare (PUT /{id}): Doar ADMIN.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> update(@PathVariable UUID id, @Valid @RequestBody PersonDetailsDTO person) {
        person.setId(id);
        personService.update(person);
        return ResponseEntity.noContent().build();
    }

    /**
     * Ștergere (DELETE /{id}): Doar ADMIN.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deletePerson(@PathVariable UUID id) {
        personService.delete(id);
        return ResponseEntity.noContent().build();
    }
}