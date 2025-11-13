package com.example.demo.dtos.builders;

import com.example.demo.dtos.PersonDTO;
import com.example.demo.dtos.PersonDetailsDTO;
import com.example.demo.entities.Person;

public class PersonBuilder {

    private PersonBuilder() {}

    public static PersonDTO toPersonDTO(Person person) {
        return new PersonDTO(person.getId(), person.getUserId(), person.getName(), person.getAge(), person.getUsername());
    }

    public static PersonDetailsDTO toPersonDetailsDTO(Person person) {
        return new PersonDetailsDTO(
                person.getId(),
                person.getName(),
                person.getAddress(),
                person.getAge(),
                person.getUserId(), // 🆕
                person.getUsername()
        );
    }

    public static Person toEntity(PersonDetailsDTO dto) {
        Person person = new Person(dto.getName(), dto.getAddress(), dto.getAge(), dto.getUserId(), dto.getUsername());
        person.setId(dto.getId());
        return person;
    }
}
