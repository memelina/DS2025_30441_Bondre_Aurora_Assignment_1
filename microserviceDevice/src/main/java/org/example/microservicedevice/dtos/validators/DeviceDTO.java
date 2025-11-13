package org.example.microservicedevice.dtos.validators;

import org.example.microservicedevice.entities.DeviceStatus;
import org.example.microservicedevice.entities.DeviceType;

import java.util.Objects;
import java.util.UUID;

public class DeviceDTO {
    private UUID id;
    private String name;
   private Double maximumConsumption;
    private DeviceType type;
    private DeviceStatus status;
    private UUID userId;
    public DeviceDTO() {}

    public DeviceDTO(UUID id, String name, Double maximumConsumption, DeviceType type, DeviceStatus status, UUID userId) {
        this.id = id;
        this.name = name;
        this.maximumConsumption = maximumConsumption;
        this.type = type;
        this.status = status;
        this.userId = userId;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Double getMaximumConsumption() {
        return maximumConsumption;
    }

    public void setMaximumConsumption(Double maximumConsumption) {
        this.maximumConsumption = maximumConsumption;
    }

    public DeviceType getType() {
        return type;
    }

    public void setType(DeviceType type) {
        this.type = type;
    }

    public DeviceStatus getStatus() {
        return status;
    }

    public void setStatus(DeviceStatus status) {
        this.status = status;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;

    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        DeviceDTO deviceDTO = (DeviceDTO) o;
        return Objects.equals(id, deviceDTO.id) && Objects.equals(name, deviceDTO.name) && Objects.equals(maximumConsumption, deviceDTO.maximumConsumption) && type == deviceDTO.type && status == deviceDTO.status && Objects.equals(userId, deviceDTO.userId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, maximumConsumption, type, status, userId);
    }
}
