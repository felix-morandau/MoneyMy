package com.moneymy.user.service;

import com.moneymy.user.dto.user.CreateUserDTO;
import com.moneymy.user.dto.user.UpdateUserDTO;
import com.moneymy.user.dto.user.UserDTO;
import com.moneymy.user.dto.user.UserMapper;
import com.moneymy.user.exception.UserAlreadyExistsException;
import com.moneymy.user.exception.UserNotFoundException;
import com.moneymy.user.model.User;
import com.moneymy.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public List<UserDTO> getUsers() {
        return userRepository.findAll().stream().map(UserMapper::toDto).toList();
    }

    public UserDTO getUser(UUID id) {
        return userRepository.findById(id)
                .map(UserMapper::toDto)
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    @Transactional
    public UserDTO createUser(CreateUserDTO createUserDTO) {
        if (userRepository.existsByEmail(createUserDTO.email())) {
            throw new UserAlreadyExistsException(createUserDTO.email());
        }

        User user = UserMapper.toEntity(createUserDTO, passwordEncoder.encode(createUserDTO.password()));
        return UserMapper.toDto(userRepository.saveAndFlush(user));
    }

    @Transactional
    public UserDTO updateUser(UUID id, UpdateUserDTO updateUserDTO) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        UserMapper.applyUpdate(user, updateUserDTO);
        return UserMapper.toDto(user);
    }

    /** Deletes the user. Their devices are removed by the database ({@code ON DELETE CASCADE} on devices.user_id). */
    @Transactional
    public void deleteUser(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        userRepository.delete(user);
    }
}
