package com.moneymy.user.service;

import com.moneymy.user.dto.device.CreateDeviceDTO;
import com.moneymy.user.dto.device.DeviceDTO;
import com.moneymy.user.dto.device.DeviceMapper;
import com.moneymy.user.dto.device.UpdateDeviceDTO;
import com.moneymy.user.exception.DeviceAlreadyExistsException;
import com.moneymy.user.exception.DeviceNotFoundException;
import com.moneymy.user.exception.UserNotFoundException;
import com.moneymy.user.model.Device;
import com.moneymy.user.model.User;
import com.moneymy.user.repository.DeviceRepository;
import com.moneymy.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * All operations are scoped to one user. A device that exists but belongs to someone else is
 * reported as not found, so ids of other users' devices are never confirmed.
 */
@Service
@RequiredArgsConstructor
public class DeviceService {

    private final DeviceRepository deviceRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<DeviceDTO> getDevices(UUID userId) {
        requireUserExists(userId);
        return deviceRepository.findByUserId(userId).stream()
                .map(DeviceMapper::toDto)
                .toList();
    }

    public DeviceDTO createDevice(UUID userId, CreateDeviceDTO createDeviceDTO) {
        User owner = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        if (deviceRepository.existsByUserIdAndName(userId, createDeviceDTO.name())) {
            throw new DeviceAlreadyExistsException(createDeviceDTO.name());
        }

        Device device = DeviceMapper.toEntity(createDeviceDTO, owner);
        try {
            return DeviceMapper.toDto(deviceRepository.save(device));
        } catch (DataIntegrityViolationException e) {
            // Lost a race with a concurrent registration of the same name: the unique constraint is the real guard.
            throw new DeviceAlreadyExistsException(createDeviceDTO.name());
        }
    }

    @Transactional
    public DeviceDTO updateDevice(UUID userId, UUID deviceId, UpdateDeviceDTO updateDeviceDTO) {
        Device device = deviceRepository.findByIdAndUserId(deviceId, userId)
                .orElseThrow(() -> new DeviceNotFoundException(deviceId));

        device.setPushToken(updateDeviceDTO.pushToken());
        device.setLastConnectedAt(Instant.now());
        // Managed entity inside the transaction: changes are flushed on commit, no explicit save needed.
        return DeviceMapper.toDto(device);
    }

    @Transactional
    public void deleteDevice(UUID userId, UUID deviceId) {
        Device device = deviceRepository.findByIdAndUserId(deviceId, userId)
                .orElseThrow(() -> new DeviceNotFoundException(deviceId));
        deviceRepository.delete(device);
    }

    private void requireUserExists(UUID userId) {
        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException(userId);
        }
    }
}
