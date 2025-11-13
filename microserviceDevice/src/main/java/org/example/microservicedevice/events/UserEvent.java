package org.example.microservicedevice.events;

import java.util.UUID;

public class UserEvent {
    private UUID userId;
    private String eventType;

    public UserEvent() {}
    public UserEvent(UUID userId, String eventType) {
        this.userId = userId;
        this.eventType = eventType;
    }

    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }
    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
}