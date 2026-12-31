package com.moneymy.user.dto.user;

import com.moneymy.user.model.Language;
import com.moneymy.user.model.Theme;
import com.moneymy.user.validation.ValidCurrency;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Request body for {@code PUT}: a full replacement of the editable profile fields, so every field
 * is required. Email, password and date of birth are deliberately not editable here.
 */
public record UpdateUserDTO(
        @NotBlank @Size(max = 100) String firstName,
        @NotBlank @Size(max = 100) String lastName,
        @NotBlank @Pattern(regexp = "^[A-Z]{2}$", message = "must be an upper-case ISO 3166-1 alpha-2 code") String country,
        @NotNull Theme theme,
        @NotBlank @ValidCurrency String preferredCurrency,
        @NotNull Language language
) {
}
