package com.moneymy.user.dto.user;

import com.moneymy.user.model.Language;
import com.moneymy.user.model.Theme;
import com.moneymy.user.model.User;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Read model of a user. This is the public API contract, deliberately separate from the
 * {@link User} entity so that the schema can change without breaking clients, and so that
 * fields like the password hash can never leak by accident.
 */
public record UserDTO(
        UUID id,
        String email,
        String firstName,
        String lastName,
        LocalDate dateOfBirth,
        String country,
        Theme theme,
        String preferredCurrency,
        Language language,
        Instant createdAt
) {
}
