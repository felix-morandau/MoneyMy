package com.moneymy.user.dto;

import com.moneymy.user.dto.device.CreateDeviceDTO;
import com.moneymy.user.dto.device.DeviceDTO;
import com.moneymy.user.dto.device.DeviceMapper;
import com.moneymy.user.dto.user.CreateUserDTO;
import com.moneymy.user.dto.user.UserMapper;
import com.moneymy.user.model.Device;
import com.moneymy.user.model.Language;
import com.moneymy.user.model.Theme;
import com.moneymy.user.model.User;
import org.junit.jupiter.api.Test;

import java.lang.reflect.RecordComponent;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Currency;

import static org.assertj.core.api.Assertions.assertThat;

class MapperTest {

    private CreateUserDTO createUser(Theme theme, Language language) {
        return new CreateUserDTO("ada@example.com", "plain-password", "Ada", "Lovelace",
                LocalDate.of(1990, 12, 10), "GB", theme, "GBP", language);
    }

    @Test
    void userToEntityKeepsEntityDefaultsWhenThemeAndLanguageOmitted() {
        User user = UserMapper.toEntity(createUser(null, null), "hashed");

        assertThat(user.getTheme()).isEqualTo(Theme.SYSTEM);
        assertThat(user.getLanguage()).isEqualTo(Language.EN);
        assertThat(user.getPasswordHash()).isEqualTo("hashed");
        assertThat(user.getPreferredCurrency()).isEqualTo(Currency.getInstance("GBP"));
        assertThat(user.getId()).isNull();
    }

    @Test
    void userToEntityUsesProvidedThemeAndLanguage() {
        User user = UserMapper.toEntity(createUser(Theme.DARK, Language.FR), "hashed");

        assertThat(user.getTheme()).isEqualTo(Theme.DARK);
        assertThat(user.getLanguage()).isEqualTo(Language.FR);
    }

    @Test
    void deviceDtoNeverContainsThePushToken() {
        assertThat(Arrays.stream(DeviceDTO.class.getRecordComponents()).map(RecordComponent::getName))
                .doesNotContain("pushToken");
    }

    @Test
    void deviceToEntityCopiesRequestFieldsAndOwner() {
        User owner = User.builder().build();

        Device device = DeviceMapper.toEntity(new CreateDeviceDTO("Phone", "ios", "token-1"), owner);

        assertThat(device.getUser()).isSameAs(owner);
        assertThat(device.getName()).isEqualTo("Phone");
        assertThat(device.getPlatform()).isEqualTo("ios");
        assertThat(device.getPushToken()).isEqualTo("token-1");
        assertThat(device.getId()).isNull();
    }
}
