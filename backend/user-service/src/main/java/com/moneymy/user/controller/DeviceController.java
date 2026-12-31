package com.moneymy.user.controller;

import com.moneymy.user.dto.device.CreateDeviceDTO;
import com.moneymy.user.dto.device.DeviceDTO;
import com.moneymy.user.dto.device.UpdateDeviceDTO;
import com.moneymy.user.service.DeviceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users/{userId}/devices")
public class DeviceController {

    private final DeviceService deviceService;

    /** {@code GET /api/users/{userId}/devices} returns 200 with the list (empty if there are none). */
    @GetMapping
    public List<DeviceDTO> getDevices(@PathVariable UUID userId) {
        return deviceService.getDevices(userId);
    }

    /**
     * {@code POST /api/users/{userId}/devices} returns 201 Created with the new device and a {@code Location}
     * header pointing at it. An invalid body yields 400; a name that is already registered yields 409.
     */
    @PostMapping
    public ResponseEntity<DeviceDTO> createDevice(@PathVariable UUID userId, @Valid @RequestBody CreateDeviceDTO request) {
        DeviceDTO created = deviceService.createDevice(userId, request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    /**
     * {@code PUT /api/users/{userId}/devices/{id}} refreshes the push token and stamps {@code lastConnectedAt}.
     * Returns 200 with the updated device, 404 if the user or device does not exist, 400 for an invalid body or id.
     */
    @PutMapping("/{id}")
    public DeviceDTO updateDevice(@PathVariable UUID userId, @PathVariable UUID id, @Valid @RequestBody UpdateDeviceDTO request) {
        return deviceService.updateDevice(userId, id, request);
    }

    /** {@code DELETE /api/users/{userId}/devices/{id}} returns 204 No Content, or 404 if the user or device does not exist. */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDevice(@PathVariable UUID userId, @PathVariable UUID id) {
        deviceService.deleteDevice(userId, id);
    }
}
