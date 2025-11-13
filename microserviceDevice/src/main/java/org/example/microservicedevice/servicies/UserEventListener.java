package org.example.microservicedevice.servicies;

import org.example.microservicedevice.events.UserEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class UserEventListener {

    private final DeviceService deviceService;

    public UserEventListener(DeviceService deviceService) {
        this.deviceService = deviceService;
    }

    @KafkaListener(topics = "user-events", groupId = "device-service-group")
    public void handleUserEvent(UserEvent event) {
        String eventType = event.getEventType();
        System.out.println("Received User Event: Type=" + eventType + ", UserID=" + event.getUserId());

        if ("DELETED".equals(eventType)) {
            // ACUM APELĂM METODA DE ȘTERGERE
            deviceService.deleteDevicesByUserId(event.getUserId());
            System.out.println("Handled DELETED event: Deleted devices for user " + event.getUserId());

        } else if ("CREATED".equals(eventType)) {
            System.out.println("Handled CREATED event: User " + event.getUserId() + " created.");

        } else if ("UPDATED".equals(eventType)) {
            System.out.println("Handled UPDATED event: User " + event.getUserId() + " updated.");

        } else {
            System.out.println("Unknown event type received: " + eventType);
        }
    }
}