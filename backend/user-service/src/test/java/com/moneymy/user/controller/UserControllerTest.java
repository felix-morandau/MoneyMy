package com.moneymy.user.controller;

import com.moneymy.user.dto.user.CreateUserDTO;
import com.moneymy.user.dto.user.UpdateUserDTO;
import com.moneymy.user.dto.user.UserDTO;
import com.moneymy.user.exception.GlobalExceptionHandler;
import com.moneymy.user.exception.UserAlreadyExistsException;
import com.moneymy.user.exception.UserNotFoundException;
import com.moneymy.user.model.Language;
import com.moneymy.user.model.Theme;
import com.moneymy.user.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    private static final String VALID_CREATE_BODY = """
            {"email":"ada@example.com","password":"plain-password","firstName":"Ada","lastName":"Lovelace",
             "dateOfBirth":"1990-12-10","country":"GB","preferredCurrency":"GBP"}""";

    private static final String VALID_UPDATE_BODY = """
            {"firstName":"Augusta","lastName":"King","country":"FR","theme":"DARK",
             "preferredCurrency":"EUR","language":"FR"}""";

    @Mock
    UserService userService;

    @InjectMocks
    UserController userController;

    MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(userController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private UserDTO dto(UUID id) {
        return new UserDTO(id, "ada@example.com", "Ada", "Lovelace", LocalDate.of(1990, 12, 10),
                "GB", Theme.SYSTEM, "GBP", Language.EN, Instant.parse("2026-01-01T00:00:00Z"));
    }

    // ---- GET ----

    @Test
    void getUsersReturns200WithList() throws Exception {
        UUID id = UUID.randomUUID();
        when(userService.getUsers()).thenReturn(List.of(dto(id)));

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id.toString()));
    }

    @Test
    void getUserReturns200WithBodyAndNoPasswordHash() throws Exception {
        UUID id = UUID.randomUUID();
        when(userService.getUser(id)).thenReturn(dto(id));

        mockMvc.perform(get("/api/users/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.firstName").value("Ada"))
                .andExpect(jsonPath("$.preferredCurrency").value("GBP"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void getUserReturns404ProblemDetailWhenMissing() throws Exception {
        UUID id = UUID.randomUUID();
        when(userService.getUser(id)).thenThrow(new UserNotFoundException(id));

        mockMvc.perform(get("/api/users/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.title").value("User not found"));
    }

    @Test
    void getUserReturns400ForMalformedUuid() throws Exception {
        mockMvc.perform(get("/api/users/not-a-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"));
    }

    // ---- POST ----

    @Test
    void createUserReturns201WithLocationAndBody() throws Exception {
        UUID id = UUID.randomUUID();
        when(userService.createUser(any(CreateUserDTO.class))).thenReturn(dto(id));

        mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content(VALID_CREATE_BODY))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/users/" + id))
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void createUserReturns409WhenEmailTaken() throws Exception {
        when(userService.createUser(any(CreateUserDTO.class)))
                .thenThrow(new UserAlreadyExistsException("ada@example.com"));

        mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content(VALID_CREATE_BODY))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.title").value("User already exists"));
    }

    @Test
    void createUserReturns400ForUnknownCurrencyCode() throws Exception {
        String body = VALID_CREATE_BODY.replace("GBP", "ZZZ");

        mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"));

        verifyNoInteractions(userService);
    }

    @Test
    void createUserReturns400ForShortPasswordAndBadEmail() throws Exception {
        String body = VALID_CREATE_BODY.replace("plain-password", "short").replace("ada@example.com", "not-an-email");

        mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }

    @Test
    void createUserReturns400ForUnsupportedPasswords() throws Exception {
        for (String password : List.of("x".repeat(73), "pässword-1", "pass word-1")) {
            String body = VALID_CREATE_BODY.replace("plain-password", password);

            mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest());
        }

        verifyNoInteractions(userService);
    }

    @Test
    void createUserReturns400ForMalformedJson() throws Exception {
        mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content("{not json"))
                .andExpect(status().isBadRequest());
    }

    // ---- PUT ----

    @Test
    void updateUserReturns200WithUpdatedBody() throws Exception {
        UUID id = UUID.randomUUID();
        when(userService.updateUser(any(UUID.class), any(UpdateUserDTO.class))).thenReturn(dto(id));

        mockMvc.perform(put("/api/users/{id}", id).contentType(MediaType.APPLICATION_JSON).content(VALID_UPDATE_BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()));
    }

    @Test
    void updateUserReturns404WhenMissing() throws Exception {
        UUID id = UUID.randomUUID();
        when(userService.updateUser(any(UUID.class), any(UpdateUserDTO.class))).thenThrow(new UserNotFoundException(id));

        mockMvc.perform(put("/api/users/{id}", id).contentType(MediaType.APPLICATION_JSON).content(VALID_UPDATE_BODY))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("User not found"));
    }

    @Test
    void updateUserReturns400WhenAFieldIsMissing() throws Exception {
        String body = """
                {"firstName":"Augusta","lastName":"King","country":"FR","preferredCurrency":"EUR","language":"FR"}""";

        mockMvc.perform(put("/api/users/{id}", UUID.randomUUID()).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }

    // ---- DELETE ----

    @Test
    void deleteUserReturns204WithNoBody() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/api/users/{id}", id))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(userService).deleteUser(id);
    }

    @Test
    void deleteUserReturns404WhenMissing() throws Exception {
        UUID id = UUID.randomUUID();
        doThrow(new UserNotFoundException(id)).when(userService).deleteUser(id);

        mockMvc.perform(delete("/api/users/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("User not found"));
    }
}
