package com.moneymy.user.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Locale;

/**
 * Languages the UI is translated into. Persisted by constant name, so never rename a constant
 * without a migration.
 */
@Getter
@RequiredArgsConstructor
public enum Language {
    EN("en"),
    RO("ro"),
    DE("de"),
    FR("fr"),
    ES("es");

    /** BCP 47 language tag, e.g. for the Accept-Language header or {@link Locale#forLanguageTag}. */
    private final String languageTag;

    public Locale toLocale() {
        return Locale.forLanguageTag(languageTag);
    }
}
