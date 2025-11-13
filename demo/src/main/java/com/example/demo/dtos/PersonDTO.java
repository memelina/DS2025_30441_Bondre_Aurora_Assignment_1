package com.example.demo.dtos;

import java.util.Objects;
import java.util.UUID;

public class PersonDTO {
    private UUID id;
    private UUID userId;
    private String name;
    private int age;
    private String username;

    public PersonDTO() {}
    public PersonDTO(UUID id, UUID userId, String name, int age, String username) {
        this.id = id; this.userId = userId; this.name = name; this.age = age; this.username = username;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PersonDTO that = (PersonDTO) o;
        return age == that.age && Objects.equals(name, that.name) && Objects.equals(username, that.username);
    }
    @Override public int hashCode() { return Objects.hash(name, age, username); }
}
