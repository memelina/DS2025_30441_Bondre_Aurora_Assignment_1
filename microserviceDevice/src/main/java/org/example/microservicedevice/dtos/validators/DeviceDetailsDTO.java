package org.example.microservicedevice.dtos.validators;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import org.example.microservicedevice.entities.DeviceType;
import org.example.microservicedevice.entities.DeviceStatus;

@JsonInclude(JsonInclude.Include.ALWAYS) // Include și câmpurile null
public class DeviceDetailsDTO {

    private UUID id;

    @NotBlank(message = "Device name is required")
    private String name;

    @NotNull(message = "Maximum consumption is required")
    private Double maximumConsumption;

    @NotNull(message = "Type is required")
    private DeviceType type;

    @NotNull(message = "Status is required")
    private DeviceStatus status;
    @JsonProperty("userId")
    private UUID userId;

    public DeviceDetailsDTO() {}

    public DeviceDetailsDTO(UUID id, String name, Double maximumConsumption,
                            DeviceType type, DeviceStatus status, UUID userId) {
        this.id = id;
        this.name = name;
        this.maximumConsumption = maximumConsumption;
        this.type = type;
        this.status = status;
        this.userId = userId;
    }

    // Getters și setters pentru toate câmpurile
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Double getMaximumConsumption() { return maximumConsumption; }
    public void setMaximumConsumption(Double maximumConsumption) { this.maximumConsumption = maximumConsumption; }

    public DeviceType getType() { return type; }
    public void setType(DeviceType type) { this.type = type; }

    public DeviceStatus getStatus() { return status; }
    public void setStatus(DeviceStatus status) { this.status = status; }

    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }
}
