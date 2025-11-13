package com.example.demo.dtos;

import com.example.demo.dtos.validators.annotation.AgeLimit;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Objects;
import java.util.UUID;

public class PersonDetailsDTO {

    private UUID id;

    private UUID userId; // 🆕 legătura cu utilizatorul din auth-service

    @NotBlank(message = "name is required")
    private String name;

    private String address;

    @NotNull(message = "age is required")
    @AgeLimit(value = 18)
    private Integer age;

    private String username;

    public PersonDetailsDTO() {
    }

    public PersonDetailsDTO(String name, String address, int age, UUID userId, String username) {
        this.name = name;
        this.address = address;
        this.age = age;
        this.userId = userId;
        this.username = username;
    }

    public PersonDetailsDTO(UUID id, String name, String address, int age, UUID userId, String username) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.age = age;
        this.userId = userId;
        this.username = username;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PersonDetailsDTO that = (PersonDetailsDTO) o;
        return age == that.age &&
                Objects.equals(name, that.name) &&
                Objects.equals(address, that.address) &&
                Objects.equals(userId, that.userId) &&
                Objects.equals(username, that.username);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, address, age, userId, username);
    }
}
