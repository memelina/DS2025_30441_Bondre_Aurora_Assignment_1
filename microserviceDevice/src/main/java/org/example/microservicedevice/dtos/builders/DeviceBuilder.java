package org.example.microservicedevice.dtos.builders;

import org.example.microservicedevice.dtos.validators.DeviceDTO;
import org.example.microservicedevice.dtos.validators.DeviceDetailsDTO;
import org.example.microservicedevice.entities.Device;

public class DeviceBuilder {

    public static DeviceDTO toDeviceDTO(Device device) {
        return new DeviceDTO(
                device.getId(),
                device.getName(),
                device.getMaximumConsumption(),
                device.getType(),
                device.getStatus(),
                device.getUserId()
        );
    }

    public static DeviceDetailsDTO toDeviceDetailsDTO(Device device) {
        if (device == null) return null;

        return new DeviceDetailsDTO(
                device.getId(),
                device.getName(),
                device.getMaximumConsumption(),
                device.getType(),
                device.getStatus(),
                device.getUserId()
        );
    }

    public static Device toEntity(DeviceDetailsDTO dto) {
        Device device = new Device();
        device.setId(dto.getId());
        device.setName(dto.getName());
        device.setMaximumConsumption(dto.getMaximumConsumption());
        device.setType(dto.getType());
        device.setStatus(dto.getStatus());
        device.setUserId(dto.getUserId());
        System.out.println("Mapping DTO to entity: userId=" + dto.getUserId());
        return device;
    }

}