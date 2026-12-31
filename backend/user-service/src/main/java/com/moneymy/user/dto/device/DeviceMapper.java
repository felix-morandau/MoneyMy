package com.moneymy.user.dto.device;

import com.moneymy.user.model.Device;
import com.moneymy.user.model.User;

public final class DeviceMapper {

    private DeviceMapper() {
    }

    public static DeviceDTO toDto(Device device) {
        return new DeviceDTO(
                device.getId(),
                device.getName(),
                device.getPlatform(),
                device.getLastConnectedAt(),
                device.getCreatedAt()
        );
    }

    /** Builds a new, unsaved device owned by {@code owner}. */
    public static Device toEntity(CreateDeviceDTO dto, User owner) {
        return Device.builder()
                .user(owner)
                .name(dto.name())
                .platform(dto.platform())
                .pushToken(dto.pushToken())
                .build();
    }
}
