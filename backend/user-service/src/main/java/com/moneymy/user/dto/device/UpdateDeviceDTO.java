package com.moneymy.user.dto.device;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request body for refreshing a device after it reconnects. Only the push token is client-supplied;
 * {@code lastConnectedAt} is set by the server so clients cannot forge it.
 */
public record UpdateDeviceDTO(
        @NotBlank @Size(max = 4096) String pushToken
) {
}
