package com.moneymy.user.service;

import com.moneymy.user.dto.device.CreateDeviceDTO;
import com.moneymy.user.dto.device.DeviceDTO;
import com.moneymy.user.dto.device.UpdateDeviceDTO;
import com.moneymy.user.exception.DeviceAlreadyExistsException;
import com.moneymy.user.exception.DeviceNotFoundException;
import com.moneymy.user.exception.UserNotFoundException;
import com.moneymy.user.model.Device;
import com.moneymy.user.model.User;
import com.moneymy.user.repository.DeviceRepository;
import com.moneymy.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DeviceServiceTest {

    @Mock
    DeviceRepository deviceRepository;

    @Mock
    UserRepository userRepository;

    @InjectMocks
    DeviceService deviceService;

    private final UUID userId = UUID.randomUUID();

    private Device device(UUID id, String name) {
        return Device.builder()
                .id(id)
                .name(name)
                .platform("ios")
                .pushToken("token-1")
                .createdAt(Instant.parse("2026-01-01T00:00:00Z"))
                .build();
    }

    private CreateDeviceDTO createRequest() {
        return new CreateDeviceDTO("Ada's iPhone", "ios", "token-1");
    }

    // ---- list ----

    @Test
    void getDevicesReturnsTheUsersDevices() {
        when(userRepository.existsById(userId)).thenReturn(true);
        when(deviceRepository.findByUserId(userId)).thenReturn(List.of(device(UUID.randomUUID(), "Phone")));

        List<DeviceDTO> devices = deviceService.getDevices(userId);

        assertThat(devices).hasSize(1);
        assertThat(devices.getFirst().name()).isEqualTo("Phone");
    }

    @Test
    void getDevicesThrowsWhenUserMissing() {
        when(userRepository.existsById(userId)).thenReturn(false);

        assertThatThrownBy(() -> deviceService.getDevices(userId)).isInstanceOf(UserNotFoundException.class);
    }

    // ---- create ----

    @Test
    void createDeviceSavesItUnderTheOwner() {
        User owner = User.builder().id(userId).build();
        when(userRepository.findById(userId)).thenReturn(Optional.of(owner));
        when(deviceRepository.existsByUserIdAndName(userId, "Ada's iPhone")).thenReturn(false);
        when(deviceRepository.save(any(Device.class))).thenAnswer(invocation -> invocation.getArgument(0));

        DeviceDTO dto = deviceService.createDevice(userId, createRequest());

        ArgumentCaptor<Device> saved = ArgumentCaptor.forClass(Device.class);
        verify(deviceRepository).save(saved.capture());
        assertThat(saved.getValue().getUser()).isSameAs(owner);
        assertThat(saved.getValue().getPushToken()).isEqualTo("token-1");
        assertThat(dto.name()).isEqualTo("Ada's iPhone");
        assertThat(dto.platform()).isEqualTo("ios");
    }

    @Test
    void createDeviceThrowsWhenUserMissing() {
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> deviceService.createDevice(userId, createRequest()))
                .isInstanceOf(UserNotFoundException.class);

        verify(deviceRepository, never()).save(any());
    }

    @Test
    void createDeviceThrowsWhenNameAlreadyUsedByThisUser() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(User.builder().id(userId).build()));
        when(deviceRepository.existsByUserIdAndName(userId, "Ada's iPhone")).thenReturn(true);

        assertThatThrownBy(() -> deviceService.createDevice(userId, createRequest()))
                .isInstanceOf(DeviceAlreadyExistsException.class);

        verify(deviceRepository, never()).save(any());
    }

    @Test
    void createDeviceMapsUniqueConstraintRaceToConflict() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(User.builder().id(userId).build()));
        when(deviceRepository.existsByUserIdAndName(userId, "Ada's iPhone")).thenReturn(false);
        when(deviceRepository.save(any(Device.class))).thenThrow(new DataIntegrityViolationException("duplicate"));

        assertThatThrownBy(() -> deviceService.createDevice(userId, createRequest()))
                .isInstanceOf(DeviceAlreadyExistsException.class);
    }

    // ---- update ----

    @Test
    void updateDeviceRefreshesTokenAndStampsLastConnected() {
        UUID deviceId = UUID.randomUUID();
        Device existing = device(deviceId, "Phone");
        when(deviceRepository.findByIdAndUserId(deviceId, userId)).thenReturn(Optional.of(existing));
        Instant before = Instant.now();

        DeviceDTO dto = deviceService.updateDevice(userId, deviceId, new UpdateDeviceDTO("token-2"));

        assertThat(existing.getPushToken()).isEqualTo("token-2");
        assertThat(existing.getLastConnectedAt()).isBetween(before, Instant.now());
        assertThat(dto.lastConnectedAt()).isEqualTo(existing.getLastConnectedAt());
    }

    @Test
    void updateDeviceThrowsWhenNotFoundForThisUser() {
        UUID deviceId = UUID.randomUUID();
        when(deviceRepository.findByIdAndUserId(deviceId, userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> deviceService.updateDevice(userId, deviceId, new UpdateDeviceDTO("token-2")))
                .isInstanceOf(DeviceNotFoundException.class);
    }

    // ---- delete ----

    @Test
    void deleteDeviceRemovesTheUsersDevice() {
        UUID deviceId = UUID.randomUUID();
        Device existing = device(deviceId, "Phone");
        when(deviceRepository.findByIdAndUserId(deviceId, userId)).thenReturn(Optional.of(existing));

        deviceService.deleteDevice(userId, deviceId);

        verify(deviceRepository).delete(existing);
    }

    @Test
    void deleteDeviceThrowsWhenNotFoundForThisUser() {
        UUID deviceId = UUID.randomUUID();
        when(deviceRepository.findByIdAndUserId(deviceId, userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> deviceService.deleteDevice(userId, deviceId))
                .isInstanceOf(DeviceNotFoundException.class);

        verify(deviceRepository, never()).delete(any());
    }
}
