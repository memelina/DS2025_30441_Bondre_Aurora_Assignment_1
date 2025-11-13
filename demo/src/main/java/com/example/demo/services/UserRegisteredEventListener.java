package com.example.demo.services;

import com.example.demo.dtos.PersonDetailsDTO;
import com.example.demo.event.UserRegisteredEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

//este un Consumator Kafka în microserviciul demo.
// Rolul său principal este de a asculta și reacționa la evenimentele de înregistrare a utilizatorilor
// , asigurând coerența datelor între microserviciul de autentificare (auth) și microserviciul demo
@Service
public class UserRegisteredEventListener {
//asigură că microserviciul demo este sincronizat cu microserviciul auth
// Astfel, atunci când un utilizator se autentifică (și este verificat de microserviciul auth)
// demo are deja o înregistrare Person asociată cu acel userId, gata pentru a stoca datele sale.
    private final PersonService personService;

    public UserRegisteredEventListener(PersonService personService) {
        this.personService = personService;
    }

    @KafkaListener(topics = "user-registered", groupId = "demo-service-group")
    public void handleUserRegisteredEvent(UserRegisteredEvent event) {
        System.out.println("Received UserRegisteredEvent: UserID=" + event.getUserId() + ", Username=" + event.getUsername() + ", Role=" + event.getRole());

        // Idempotent create/update for Person
        try {
            var existing = personService.findPersonByUserId(event.getUserId());
            // If found, optionally update username if changed
            if (existing != null && existing.getUsername() != null && !existing.getUsername().equals(event.getUsername())) {
                existing.setUsername(event.getUsername());
                personService.update(existing);
                System.out.println("Person updated for user " + event.getUserId());
            } else {
                System.out.println("Person already exists for user " + event.getUserId() + ", skipping creation");
            }
        } catch (Exception notFound) {
            // Create Person if not exists
            PersonDetailsDTO personDTO = new PersonDetailsDTO();
            personDTO.setUserId(event.getUserId());
            personDTO.setName(event.getUsername());
            personDTO.setAddress("Default Address");
            personDTO.setAge(18);
            personDTO.setUsername(event.getUsername());
            try {
                personService.insert(personDTO);
                System.out.println("Person created for user " + event.getUserId());
            } catch (Exception e) {
                System.err.println("Error creating person for user " + event.getUserId() + ": " + e.getMessage());
            }
        }
    }
}