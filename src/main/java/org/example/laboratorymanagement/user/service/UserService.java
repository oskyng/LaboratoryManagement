package org.example.laboratorymanagement.user.service;

import lombok.extern.slf4j.Slf4j;
import org.example.laboratorymanagement.exception.ResourceNotFoundException;
import org.example.laboratorymanagement.user.dto.*;
import org.example.laboratorymanagement.user.model.Role;
import org.example.laboratorymanagement.user.model.User;
import org.example.laboratorymanagement.user.repository.IRolRepository;
import org.example.laboratorymanagement.user.repository.IUserRepository;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class UserService implements IUserService {

    private final IUserRepository userRepository;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final IRolRepository iRolRepository;

    public UserService(IUserRepository userRepository, IRolRepository iRolRepository) {
        this.userRepository = userRepository;
        this.iRolRepository = iRolRepository;
    }

    @Override
    public List<UserResponse> findAll() {
        return userRepository.findAll().stream().map(this::toUserResponse).collect(Collectors.toList());
    }

    @Override
    public UserResponse findByEmail(String email) {
        log.info("Buscando usuario por email: {}", email);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con email: " + email));
        return toUserResponse(user);
    }

    @Override
    public LoginResponse login(LoginDTO login) {
        User foundUser = userRepository.findByEmail(login.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con email: " + login.getEmail()));

        String raw = login.getPassword();
        String stored = foundUser.getPassword();

        boolean matches = false;
        try {
            matches = passwordEncoder.matches(raw, stored);
        } catch (Exception ignored) {
        }
        if (!matches) {
            matches = stored != null && stored.equals(raw);
        }

        if (!matches) {
            throw new IllegalArgumentException("Usuario y/o contraseña incorrecto");
        }

        return toLoginResponse(foundUser);
    }

    @Override
    public UserResponse create(UserCreateRequest request) {
        log.info("Creando usuario: {}", request.getEmail());

        userRepository.findByEmail(request.getEmail()).ifPresent(existing -> {
            log.warn("Intento de duplicar email: {}", request.getEmail());
            throw new IllegalArgumentException("El email ya está registrado");
        });

        User user = new User();
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        Role role = iRolRepository.findByName(request.getRole())
                .orElseThrow(() -> new ResourceNotFoundException("Rol no encontrado: " + request.getRole()));
        user.setRole(role);

        User savedUser = userRepository.save(user);
        log.info("Usuario creado con ID: {}", savedUser.getId());
        return toUserResponse(savedUser);
    }

    @Override
    public UserResponse update(Long id, UserUpdateRequest request) {
        log.info("Actualizando usuario ID: {}", id);
        User foundUser = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con ID: " + id));

        if (request.getEmail() != null && !foundUser.getEmail().equalsIgnoreCase(request.getEmail())) {
            userRepository.findByEmail(request.getEmail()).ifPresent(other -> {
                log.warn("Email ya registrado por otro usuario: {}", request.getEmail());
                throw new IllegalArgumentException("El email ya está registrado por otro usuario");
            });
            foundUser.setEmail(request.getEmail());
        }

        if (request.getFullName() != null) {
            foundUser.setFullName(request.getFullName());
        }

        if (request.getRole() != null) {
            Role role = iRolRepository.findByName(request.getRole())
                    .orElseThrow(() -> new ResourceNotFoundException("Rol no encontrado: " + request.getRole()));
            foundUser.setRole(role);
        }

        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            if (looksLikeBCrypt(request.getPassword())) {
                foundUser.setPassword(request.getPassword());
            } else {
                foundUser.setPassword(passwordEncoder.encode(request.getPassword()));
            }
        }

        User updatedUser = userRepository.save(foundUser);
        log.info("Usuario actualizado ID: {}", updatedUser.getId());
        return toUserResponse(updatedUser);
    }

    @Override
    public void delete(Long id) {
        userRepository.deleteById(id);
    }

    private boolean looksLikeBCrypt(String value) {
        return value != null && value.startsWith("$2");
    }

    private UserResponse toUserResponse(User user) {
        UserResponse dto = new UserResponse();
        dto.setId(user.getId());
        dto.setFullName(user.getFullName());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getRole() != null ? user.getRole().getName() : null);
        return dto;
    }

    private LoginResponse toLoginResponse(User user) {
        LoginResponse dto = new LoginResponse();
        dto.setId(user.getId());
        dto.setFullName(user.getFullName());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getRole() != null ? user.getRole().getName() : null);
        return dto;
    }
}
