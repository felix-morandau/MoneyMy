package com.moneymy.user.dto.device;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Request body for registering a device. The owning user comes from the URL, not the body. */
public record CreateDeviceDTO(
        @NotBlank @Size(max = 255) String name,
        @NotBlank @Size(max = 255) String platform,
        @NotBlank @Size(max = 4096) String pushToken
) {
}
