package com.moneymy.user.exception;

public class DeviceAlreadyExistsException extends RuntimeException {

    public DeviceAlreadyExistsException(String name) {
        super("A device named '" + name + "' already exists");
    }
}
