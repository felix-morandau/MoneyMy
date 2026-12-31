package com.moneymy.user.controller;

import com.moneymy.user.dto.user.CreateUserDTO;
import com.moneymy.user.dto.user.UpdateUserDTO;
import com.moneymy.user.dto.user.UserDTO;
import com.moneymy.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /** {@code GET /api/users} returns 200 with the list (empty if there are none). */
    @GetMapping
    public List<UserDTO> getUsers() {
        return userService.getUsers();
    }

    /** {@code GET /api/users/{id}} returns 200, or 404 if the user does not exist. */
    @GetMapping("/{id}")
    public UserDTO getUser(@PathVariable UUID id) {
        return userService.getUser(id);
    }

    /**
     * {@code POST /api/users} returns 201 Created with the new user and a {@code Location} header.
     * An invalid body yields 400; an email that is already registered yields 409.
     */
    @PostMapping
    public ResponseEntity<UserDTO> createUser(@Valid @RequestBody CreateUserDTO request) {
        UserDTO created = userService.createUser(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    /**
     * {@code PUT /api/users/{id}} replaces the editable profile fields and returns 200 with the
     * updated user. 404 if the user does not exist, 400 for an invalid body or id.
     */
    @PutMapping("/{id}")
    public UserDTO updateUser(@PathVariable UUID id, @Valid @RequestBody UpdateUserDTO request) {
        return userService.updateUser(id, request);
    }

    /** {@code DELETE /api/users/{id}} returns 204 and also removes the user's devices; 404 if missing. */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable UUID id) {
        userService.deleteUser(id);
    }
}
