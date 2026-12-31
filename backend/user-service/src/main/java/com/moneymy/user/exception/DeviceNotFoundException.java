package com.moneymy.user.exception;

import java.util.UUID;

public class DeviceNotFoundException extends RuntimeException {
    public DeviceNotFoundException(UUID uuid) {
        super("No device with id " + uuid);
    }
}
