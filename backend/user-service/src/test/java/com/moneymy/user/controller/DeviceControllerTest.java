package com.moneymy.user.controller;

import com.moneymy.user.dto.device.CreateDeviceDTO;
import com.moneymy.user.dto.device.DeviceDTO;
import com.moneymy.user.dto.device.UpdateDeviceDTO;
import com.moneymy.user.exception.DeviceAlreadyExistsException;
import com.moneymy.user.exception.DeviceNotFoundException;
import com.moneymy.user.exception.GlobalExceptionHandler;
import com.moneymy.user.exception.UserNotFoundException;
import com.moneymy.user.service.DeviceService;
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
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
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
class DeviceControllerTest {

    private static final String CREATE_BODY = """
            {"name":"Ada's iPhone","platform":"ios","pushToken":"token-1"}""";

    private static final String UPDATE_BODY = """
            {"pushToken":"token-2"}""";

    @Mock
    DeviceService deviceService;

    @InjectMocks
    DeviceController deviceController;

    MockMvc mockMvc;

    final UUID userId = UUID.randomUUID();
    final UUID deviceId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(deviceController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private DeviceDTO dto() {
        return new DeviceDTO(deviceId, "Ada's iPhone", "ios", null, Instant.parse("2026-01-01T00:00:00Z"));
    }

    // ---- GET ----

    @Test
    void getDevicesReturns200AndNeverExposesPushToken() throws Exception {
        when(deviceService.getDevices(userId)).thenReturn(List.of(dto()));

        mockMvc.perform(get("/api/users/{userId}/devices", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(deviceId.toString()))
                .andExpect(jsonPath("$[0].pushToken").doesNotExist());
    }

    @Test
    void getDevicesReturns200WithEmptyListWhenNone() throws Exception {
        when(deviceService.getDevices(userId)).thenReturn(List.of());

        mockMvc.perform(get("/api/users/{userId}/devices", userId))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void getDevicesReturns404WhenUserMissing() throws Exception {
        when(deviceService.getDevices(userId)).thenThrow(new UserNotFoundException(userId));

        mockMvc.perform(get("/api/users/{userId}/devices", userId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("User not found"));
    }

    @Test
    void getDevicesReturns400ForMalformedUserId() throws Exception {
        mockMvc.perform(get("/api/users/not-a-uuid/devices"))
                .andExpect(status().isBadRequest());
    }

    // ---- POST ----

    @Test
    void createDeviceReturns201WithLocationAndBody() throws Exception {
        when(deviceService.createDevice(eq(userId), any(CreateDeviceDTO.class))).thenReturn(dto());

        mockMvc.perform(post("/api/users/{userId}/devices", userId)
                        .contentType(MediaType.APPLICATION_JSON).content(CREATE_BODY))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location",
                        "http://localhost/api/users/" + userId + "/devices/" + deviceId))
                .andExpect(jsonPath("$.name").value("Ada's iPhone"))
                .andExpect(jsonPath("$.pushToken").doesNotExist());
    }

    @Test
    void createDeviceReturns409WhenNameAlreadyRegistered() throws Exception {
        when(deviceService.createDevice(eq(userId), any(CreateDeviceDTO.class)))
                .thenThrow(new DeviceAlreadyExistsException("Ada's iPhone"));

        mockMvc.perform(post("/api/users/{userId}/devices", userId)
                        .contentType(MediaType.APPLICATION_JSON).content(CREATE_BODY))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.title").value("Device already exists"));
    }

    @Test
    void createDeviceReturns404WhenUserMissing() throws Exception {
        when(deviceService.createDevice(eq(userId), any(CreateDeviceDTO.class)))
                .thenThrow(new UserNotFoundException(userId));

        mockMvc.perform(post("/api/users/{userId}/devices", userId)
                        .contentType(MediaType.APPLICATION_JSON).content(CREATE_BODY))
                .andExpect(status().isNotFound());
    }

    @Test
    void createDeviceReturns400WhenFieldsBlank() throws Exception {
        String body = """
                {"name":"","platform":"ios","pushToken":"token-1"}""";

        mockMvc.perform(post("/api/users/{userId}/devices", userId)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(deviceService);
    }

    // ---- PUT ----

    @Test
    void updateDeviceReturns200WithUpdatedBody() throws Exception {
        when(deviceService.updateDevice(eq(userId), eq(deviceId), any(UpdateDeviceDTO.class))).thenReturn(dto());

        mockMvc.perform(put("/api/users/{userId}/devices/{id}", userId, deviceId)
                        .contentType(MediaType.APPLICATION_JSON).content(UPDATE_BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(deviceId.toString()));
    }

    @Test
    void updateDeviceReturns404WhenDeviceMissing() throws Exception {
        when(deviceService.updateDevice(eq(userId), eq(deviceId), any(UpdateDeviceDTO.class)))
                .thenThrow(new DeviceNotFoundException(deviceId));

        mockMvc.perform(put("/api/users/{userId}/devices/{id}", userId, deviceId)
                        .contentType(MediaType.APPLICATION_JSON).content(UPDATE_BODY))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Device not found"));
    }

    @Test
    void deviceRequestsReturn400WhenTokenTooLong() throws Exception {
        String token = "t".repeat(4097);

        mockMvc.perform(post("/api/users/{userId}/devices", userId)
                        .contentType(MediaType.APPLICATION_JSON).content(CREATE_BODY.replace("token-1", token)))
                .andExpect(status().isBadRequest());
        mockMvc.perform(put("/api/users/{userId}/devices/{id}", userId, deviceId)
                        .contentType(MediaType.APPLICATION_JSON).content(UPDATE_BODY.replace("token-2", token)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(deviceService);
    }

    @Test
    void updateDeviceReturns400WhenTokenBlank() throws Exception {
        mockMvc.perform(put("/api/users/{userId}/devices/{id}", userId, deviceId)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"pushToken\":\" \"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(deviceService);
    }

    // ---- DELETE ----

    @Test
    void deleteDeviceReturns204WithNoBody() throws Exception {
        mockMvc.perform(delete("/api/users/{userId}/devices/{id}", userId, deviceId))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(deviceService).deleteDevice(userId, deviceId);
    }

    @Test
    void deleteDeviceReturns404WhenMissing() throws Exception {
        doThrow(new DeviceNotFoundException(deviceId)).when(deviceService).deleteDevice(userId, deviceId);

        mockMvc.perform(delete("/api/users/{userId}/devices/{id}", userId, deviceId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Device not found"));
    }
}
