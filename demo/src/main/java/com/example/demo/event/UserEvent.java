package com.example.demo.event;

import java.util.UUID;
//ce o sa primeasca device
public class UserEvent {
    private UUID userId;
    private String eventType; // CREATED, UPDATED, DELETED

    public UserEvent() {}

    public UserEvent(UUID userId, String eventType) {
        this.userId = userId;
        this.eventType = eventType;
    }

    // Getters și setters
    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }
    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
}
