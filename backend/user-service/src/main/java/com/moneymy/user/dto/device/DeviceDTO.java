package com.moneymy.user.dto.device;

import java.time.Instant;
import java.util.UUID;

/** Read model of a device. The push token is deliberately omitted: it must never leave the backend. */
public record DeviceDTO(
        UUID id,
        String name,
        String platform,
        Instant lastConnectedAt,
        Instant createdAt
) {
}
