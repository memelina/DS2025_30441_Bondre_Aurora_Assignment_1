package com.example.demo.services;

import com.example.demo.dtos.PersonDTO;
import com.example.demo.dtos.PersonDetailsDTO;
import com.example.demo.dtos.builders.PersonBuilder;
import com.example.demo.entities.Person;
import com.example.demo.event.UserEvent;
import com.example.demo.handlers.exceptions.model.ResourceNotFoundException;
import com.example.demo.repositories.PersonRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PersonService {

    private static final Logger LOGGER = LoggerFactory.getLogger(PersonService.class);
    private final PersonRepository personRepository;
    private final KafkaTemplate<String, UserEvent> kafkaTemplate;

    @Autowired
    public PersonService(PersonRepository personRepository,
                         KafkaTemplate<String, UserEvent> kafkaTemplate) {
        this.personRepository = personRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    /**
     * Returnează toate persoanele (doar pentru ADMIN).
     */
    public List<PersonDTO> findPersons() {
        return personRepository.findAll()
                .stream()
                .map(PersonBuilder::toPersonDTO)
                .collect(Collectors.toList());
    }

    /**
     * Găsește o persoană după ID-ul intern (UUID).
     */
    public PersonDetailsDTO findPersonById(UUID id) {
        Person person = personRepository.findById(id)
                .orElseThrow(() -> {
                    LOGGER.error("Person with id {} was not found in db", id);
                    return new ResourceNotFoundException(Person.class.getSimpleName() + " with id: " + id);
                });

        return PersonBuilder.toPersonDetailsDTO(person);
    }

    /**
     * Găsește o persoană după userId-ul asociat (pentru CLIENT).
     */
    public PersonDetailsDTO findPersonByUserId(UUID userId) {
        Person person = personRepository.findByUserId(userId)
                .orElseThrow(() -> {
                    LOGGER.error("Person with userId {} was not found in db", userId);
                    return new ResourceNotFoundException(Person.class.getSimpleName() + " with userId: " + userId);
                });
        return PersonBuilder.toPersonDetailsDTO(person);
    }


    /**
     * Creează o nouă persoană și trimite un eveniment Kafka.
     */
    public UUID insert(PersonDetailsDTO personDTO) {
        Person person = PersonBuilder.toEntity(personDTO);
        person = personRepository.save(person);

        // Publish event
        UserEvent event = new UserEvent(person.getId(), "CREATED");
        kafkaTemplate.send("user-events", event);

        LOGGER.debug("Person with id {} was inserted in db", person.getId());
        return person.getId();
    }

    /**
     * Actualizează o persoană existentă și trimite un eveniment Kafka.
     */
    public UUID update(PersonDetailsDTO personDetailsDTO) {
        UUID id = personDetailsDTO.getId();
        Person existingPerson = personRepository.findById(id)
                .orElseThrow(() -> {
                    LOGGER.error("Person with id {} was not found in db for update", id);
                    return new ResourceNotFoundException(Person.class.getSimpleName() + " with id: " + id);
                });

        existingPerson.setName(personDetailsDTO.getName());
        existingPerson.setAddress(personDetailsDTO.getAddress());
        existingPerson.setAge(personDetailsDTO.getAge());
        existingPerson.setUserId(personDetailsDTO.getUserId());

        personRepository.save(existingPerson);

        // Publish update event
        UserEvent event = new UserEvent(id, "UPDATED");
        kafkaTemplate.send("user-events", event);

        LOGGER.debug("Person with id {} was updated in db", id);
        return id;
    }

    /**
     * Șterge o persoană și publică un eveniment Kafka.
     */
    public void delete(UUID id) {
        if (!personRepository.existsById(id)) {
            throw new ResourceNotFoundException("Person with id: " + id + " not found");
        }

        personRepository.deleteById(id);

        // Publish delete event
        UserEvent event = new UserEvent(id, "DELETED");
        kafkaTemplate.send("user-events", event);

        LOGGER.debug("Person with id {} was deleted from db", id);
    }
}
