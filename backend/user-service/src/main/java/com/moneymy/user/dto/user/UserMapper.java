package com.moneymy.user.dto.user;

import com.moneymy.user.model.User;

import java.util.Currency;

public final class UserMapper {

    private UserMapper() {
    }

    public static UserDTO toDto(User user) {
        return new UserDTO(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getDateOfBirth(),
                user.getCountry(),
                user.getTheme(),
                user.getPreferredCurrency().getCurrencyCode(),
                user.getLanguage(),
                user.getCreatedAt()
        );
    }

    /** Applies the editable profile fields in place; the entity is expected to be managed. */
    public static void applyUpdate(User user, UpdateUserDTO dto) {
        user.setFirstName(dto.firstName());
        user.setLastName(dto.lastName());
        user.setCountry(dto.country());
        user.setTheme(dto.theme());
        user.setPreferredCurrency(Currency.getInstance(dto.preferredCurrency()));
        user.setLanguage(dto.language());
    }

    /**
     * Builds a new, unsaved entity. The hash is passed in because hashing is the service's job,
     * not the mapper's. A null theme or language keeps the entity default.
     */
    public static User toEntity(CreateUserDTO dto, String passwordHash) {
        User user = User.builder()
                .email(dto.email())
                .passwordHash(passwordHash)
                .firstName(dto.firstName())
                .lastName(dto.lastName())
                .dateOfBirth(dto.dateOfBirth())
                .country(dto.country())
                .preferredCurrency(Currency.getInstance(dto.preferredCurrency()))
                .build();
        if (dto.theme() != null) {
            user.setTheme(dto.theme());
        }
        if (dto.language() != null) {
            user.setLanguage(dto.language());
        }
        return user;
    }
}
