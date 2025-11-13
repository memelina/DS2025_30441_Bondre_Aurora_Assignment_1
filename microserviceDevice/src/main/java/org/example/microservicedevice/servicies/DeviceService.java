package org.example.microservicedevice.servicies;

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.example.microservicedevice.dtos.builders.DeviceBuilder;
import org.example.microservicedevice.dtos.validators.DeviceDetailsDTO;
import org.example.microservicedevice.entities.Device;
import org.example.microservicedevice.entities.DeviceStatus;
import org.example.microservicedevice.handlers.exceptions.model.ResourceNotFoundException;
import org.example.microservicedevice.repositories.DeviceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class DeviceService {
    private static final Logger LOGGER = LoggerFactory.getLogger(DeviceService.class);
    private final DeviceRepository deviceRepository;

    public DeviceService(DeviceRepository deviceRepository) {
        this.deviceRepository = deviceRepository;
    }

    public List<DeviceDetailsDTO> findDevices() {
        return deviceRepository.findAll()
                .stream()
                .map(DeviceBuilder::toDeviceDetailsDTO)
                .collect(Collectors.toList());
    }

    public DeviceDetailsDTO findDeviceById(UUID id) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> {
                    LOGGER.error("Device with id {} was not found in db", id);
                    return new ResourceNotFoundException("Device with id: " + id);
                });
        return DeviceBuilder.toDeviceDetailsDTO(device);
    }

    public UUID insert(@Valid DeviceDetailsDTO deviceDTO) {

        Device device = DeviceBuilder.toEntity(deviceDTO);
        device = deviceRepository.save(device);
        LOGGER.debug("Device with id {} was inserted in db", device.getId());
        return device.getId();
    }

    public void update(UUID id, @Valid DeviceDetailsDTO deviceDTO) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Device with id: " + id + " not found"));


        device.setName(deviceDTO.getName());
        device.setMaximumConsumption(deviceDTO.getMaximumConsumption());
        device.setType(deviceDTO.getType());
        device.setStatus(deviceDTO.getStatus());
        device.setUserId(deviceDTO.getUserId()); // Actualizează userId-ul
        deviceRepository.save(device);
        LOGGER.debug("Device with id {} was updated in db", id);
    }

    public void delete(UUID id) {
        if (!deviceRepository.existsById(id)) {
            LOGGER.error("Attempted to delete non-existent device with id {}", id);
            throw new ResourceNotFoundException("Device with id: " + id + " not found");
        }
        deviceRepository.deleteById(id);
        LOGGER.debug("Device with id {} was deleted from db", id);
    }


    @Transactional
    public void deleteDevicesByUserId(UUID userId) { // Numele metodei a fost schimbat
        List<Device> devices = deviceRepository.findByUserId(userId);
        if (!devices.isEmpty()) {
            deviceRepository.deleteAll(devices);
            LOGGER.debug("Deleted {} devices associated with user {}", devices.size(), userId);
        } else {
            LOGGER.debug("No devices found to delete for user {}", userId);
        }
    }

    public void assignUserToDevice(UUID deviceId, UUID userId) {


        var device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Device with id: " + deviceId + " not found"));

        device.setUserId(userId);
        deviceRepository.save(device);
        LOGGER.debug("Assigned user {} to device {}", userId, deviceId);
    }

    public List<DeviceDetailsDTO> findDevicesByUserId(UUID userId) {
        return deviceRepository.findByUserId(userId)
                .stream()
                .map(DeviceBuilder::toDeviceDetailsDTO)
                .collect(Collectors.toList());
    }

}