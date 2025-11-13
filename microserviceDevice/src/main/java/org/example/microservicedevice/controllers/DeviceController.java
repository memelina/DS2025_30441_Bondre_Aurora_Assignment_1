package org.example.microservicedevice.controllers;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.example.microservicedevice.dtos.validators.DeviceDetailsDTO;
import org.example.microservicedevice.servicies.DeviceService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/devices")
@Validated
public class DeviceController {

    private final DeviceService deviceService;

    public DeviceController(DeviceService deviceService) {
        this.deviceService = deviceService;
    }


    @GetMapping
    public ResponseEntity<List<DeviceDetailsDTO>> getDevices(HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        String userId = (String) request.getAttribute("userId");
        if ("ADMIN".equals(role)) {
            return ResponseEntity.ok(deviceService.findDevices());
        }
        if (userId == null) {
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.ok(deviceService.findDevicesByUserId(UUID.fromString(userId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DeviceDetailsDTO> getDevice(@PathVariable UUID id, HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        String userId = (String) request.getAttribute("userId");

        DeviceDetailsDTO device = deviceService.findDeviceById(id);

        if ("CLIENT".equals(role)) {
            if (device.getUserId() == null || !device.getUserId().equals(UUID.fromString(userId))) {
                return ResponseEntity.status(403).build();
            }
        }

        return ResponseEntity.ok(device);
    }

    @PostMapping
    public ResponseEntity<Void> create(@Valid @RequestBody DeviceDetailsDTO device, HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!"ADMIN".equals(role)) {
            return ResponseEntity.status(403).build();
        }
        UUID id = deviceService.insert(device);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(id)
                .toUri();
        return ResponseEntity.created(location).build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> update(@PathVariable UUID id,
                                       @Valid @RequestBody DeviceDetailsDTO deviceDetails,
                                       HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!"ADMIN".equals(role)) {
            return ResponseEntity.status(403).build();
        }
        deviceService.update(id, deviceDetails);
        return ResponseEntity.noContent().build();
    }

    // Asignarea se poate face prin update cu userId în payload; nu expunem rute separate

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDevice(@PathVariable UUID id, HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!"ADMIN".equals(role)) {
            return ResponseEntity.status(403).build();
        }
        deviceService.delete(id);
        return ResponseEntity.noContent().build();
    }
}