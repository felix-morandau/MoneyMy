package com.moneymy.user.dto.user;

import com.moneymy.user.model.Language;
import com.moneymy.user.model.Theme;
import com.moneymy.user.validation.ValidCurrency;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.Locale;

/**
 * Request body for registering a user. Server-generated values (id, createdAt) are not part of it.
 * The raw {@code password} is hashed by the service and never stored or returned.
 * It is limited to printable ASCII without spaces, so 72 characters is also BCrypt's 72-byte limit.
 * The email is lower-cased so that addresses differing only in case count as the same account.
 * {@code theme} and {@code language} are optional and fall back to the entity defaults.
 */
public record CreateUserDTO(
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(min = 8, max = 72)
        @Pattern(regexp = "^[!-~]*$", message = "may only contain unaccented letters, digits and symbols, without spaces")
        String password,
        @NotBlank @Size(max = 100) String firstName,
        @NotBlank @Size(max = 100) String lastName,
        @NotNull @Past LocalDate dateOfBirth,
        @NotBlank @Pattern(regexp = "^[A-Z]{2}$", message = "must be an upper-case ISO 3166-1 alpha-2 code") String country,
        Theme theme,
        @NotBlank @ValidCurrency String preferredCurrency,
        Language language
) {
    public CreateUserDTO {
        if (email != null) {
            email = email.toLowerCase(Locale.ROOT);
        }
    }
}
