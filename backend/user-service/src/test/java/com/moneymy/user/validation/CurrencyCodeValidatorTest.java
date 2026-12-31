package com.moneymy.user.validation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class CurrencyCodeValidatorTest {

    private final CurrencyCodeValidator validator = new CurrencyCodeValidator();

    @ParameterizedTest
    @ValueSource(strings = {"GBP", "EUR", "USD", "RON"})
    void acceptsRealIsoCodes(String code) {
        assertThat(validator.isValid(code, null)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"ZZZ", "gbp", "GB", "GBPP", "", " "})
    void rejectsUnknownOrMalformedCodes(String code) {
        assertThat(validator.isValid(code, null)).isFalse();
    }

    @Test
    void treatsNullAsValidSoNotBlankOwnsPresence() {
        assertThat(validator.isValid(null, null)).isTrue();
    }
}
