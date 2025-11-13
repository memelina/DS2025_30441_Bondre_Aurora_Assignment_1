package org.example.microservicedevice.repositories;

import org.example.microservicedevice.entities.Device;
import org.example.microservicedevice.entities.DeviceStatus;
import org.example.microservicedevice.entities.DeviceType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DeviceRepository extends JpaRepository<Device, UUID> {

    // Find devices by user
    List<Device> findByUserId(UUID userId);


}
