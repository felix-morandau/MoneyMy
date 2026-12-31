package com.moneymy.user.service;

import com.moneymy.user.dto.user.CreateUserDTO;
import com.moneymy.user.dto.user.UpdateUserDTO;
import com.moneymy.user.dto.user.UserDTO;
import com.moneymy.user.exception.UserAlreadyExistsException;
import com.moneymy.user.exception.UserNotFoundException;
import com.moneymy.user.model.Language;
import com.moneymy.user.model.Theme;
import com.moneymy.user.model.User;
import com.moneymy.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.Currency;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    UserRepository userRepository;

    @Mock
    PasswordEncoder passwordEncoder;

    @InjectMocks
    UserService userService;

    private User user(UUID id) {
        return User.builder()
                .id(id)
                .email("ada@example.com")
                .passwordHash("hash")
                .firstName("Ada")
                .lastName("Lovelace")
                .dateOfBirth(LocalDate.of(1990, 12, 10))
                .country("GB")
                .preferredCurrency(Currency.getInstance("GBP"))
                .build();
    }

    private CreateUserDTO createRequest() {
        return new CreateUserDTO("ada@example.com", "plain-password", "Ada", "Lovelace",
                LocalDate.of(1990, 12, 10), "GB", null, "GBP", null);
    }

    // ---- reads ----

    @Test
    void getUsersMapsAllEntitiesToDtos() {
        UUID id = UUID.randomUUID();
        when(userRepository.findAll()).thenReturn(List.of(user(id)));

        List<UserDTO> users = userService.getUsers();

        assertThat(users).hasSize(1);
        assertThat(users.getFirst().id()).isEqualTo(id);
        assertThat(users.getFirst().firstName()).isEqualTo("Ada");
    }

    @Test
    void getUsersReturnsEmptyListWhenNoUsers() {
        when(userRepository.findAll()).thenReturn(List.of());

        assertThat(userService.getUsers()).isEmpty();
    }

    @Test
    void getUserMapsEntityToDto() {
        UUID id = UUID.randomUUID();
        when(userRepository.findById(id)).thenReturn(Optional.of(user(id)));

        UserDTO dto = userService.getUser(id);

        assertThat(dto.id()).isEqualTo(id);
        assertThat(dto.firstName()).isEqualTo("Ada");
        assertThat(dto.preferredCurrency()).isEqualTo("GBP");
    }

    @Test
    void getUserThrowsWhenMissing() {
        UUID id = UUID.randomUUID();
        when(userRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUser(id)).isInstanceOf(UserNotFoundException.class);
    }

    // ---- create ----

    @Test
    void createUserStoresHashedPasswordNotThePlainOne() {
        when(userRepository.existsByEmail("ada@example.com")).thenReturn(false);
        when(passwordEncoder.encode("plain-password")).thenReturn("hashed");
        when(userRepository.saveAndFlush(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserDTO dto = userService.createUser(createRequest());

        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(userRepository).saveAndFlush(saved.capture());
        assertThat(saved.getValue().getPasswordHash()).isEqualTo("hashed");
        assertThat(saved.getValue().getEmail()).isEqualTo("ada@example.com");
        assertThat(dto.email()).isEqualTo("ada@example.com");
        assertThat(dto.preferredCurrency()).isEqualTo("GBP");
    }

    @Test
    void createUserThrowsWhenEmailAlreadyRegistered() {
        when(userRepository.existsByEmail("ada@example.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.createUser(createRequest()))
                .isInstanceOf(UserAlreadyExistsException.class);

        verify(userRepository, never()).saveAndFlush(any());
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void createUserTreatsEmailsDifferingOnlyInCaseAsTheSame() {
        when(userRepository.existsByEmail("ada@example.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.createUser(new CreateUserDTO("Ada@Example.COM", "plain-password",
                "Ada", "Lovelace", LocalDate.of(1990, 12, 10), "GB", null, "GBP", null)))
                .isInstanceOf(UserAlreadyExistsException.class);
    }

    // ---- update ----

    @Test
    void updateUserReplacesEditableFieldsAndKeepsTheRest() {
        UUID id = UUID.randomUUID();
        User existing = user(id);
        when(userRepository.findById(id)).thenReturn(Optional.of(existing));

        UserDTO dto = userService.updateUser(id, new UpdateUserDTO(
                "Augusta", "King", "FR", Theme.DARK, "EUR", Language.FR));

        assertThat(dto.firstName()).isEqualTo("Augusta");
        assertThat(dto.lastName()).isEqualTo("King");
        assertThat(dto.country()).isEqualTo("FR");
        assertThat(dto.theme()).isEqualTo(Theme.DARK);
        assertThat(dto.preferredCurrency()).isEqualTo("EUR");
        assertThat(dto.language()).isEqualTo(Language.FR);
        // not editable through PUT
        assertThat(existing.getEmail()).isEqualTo("ada@example.com");
        assertThat(existing.getPasswordHash()).isEqualTo("hash");
        assertThat(existing.getDateOfBirth()).isEqualTo(LocalDate.of(1990, 12, 10));
    }

    @Test
    void updateUserThrowsWhenMissing() {
        UUID id = UUID.randomUUID();
        when(userRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.updateUser(id,
                new UpdateUserDTO("A", "B", "GB", Theme.SYSTEM, "GBP", Language.EN)))
                .isInstanceOf(UserNotFoundException.class);
    }

    // ---- delete ----

    @Test
    void deleteUserDeletesTheUser() {
        UUID id = UUID.randomUUID();
        User existing = user(id);
        when(userRepository.findById(id)).thenReturn(Optional.of(existing));

        userService.deleteUser(id);

        verify(userRepository).delete(existing);
    }

    @Test
    void deleteUserThrowsWhenMissingAndDeletesNothing() {
        UUID id = UUID.randomUUID();
        when(userRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.deleteUser(id)).isInstanceOf(UserNotFoundException.class);

        verify(userRepository, never()).delete(any());
    }
}
