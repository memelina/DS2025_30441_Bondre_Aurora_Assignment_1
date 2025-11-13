package org.example.auth.events;

import org.example.auth.entities.Role;

import java.util.UUID;

//definește structura exactă a datelor care vor fi trimise ca mesaj către un topic Kafka
public class UserRegisteredEvent {
    private UUID userId;
    private String username;
    private Role role;

    public UserRegisteredEvent() {}

    public UserRegisteredEvent(UUID userId, String username, Role role) {
        this.userId = userId;
        this.username = username;
        this.role = role;
    }



    // Getters and setters
    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
}