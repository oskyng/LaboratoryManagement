package org.example.laboratorymanagement.user.service;

import lombok.extern.slf4j.Slf4j;
import org.example.laboratorymanagement.exception.ResourceNotFoundException;
import org.example.laboratorymanagement.user.dto.LoginDTO;
import org.example.laboratorymanagement.user.model.User;
import org.example.laboratorymanagement.user.repository.IUserRepository;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class UserService implements IUserService {

    private final IUserRepository userRepository;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserService(IUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Override
    public User findByEmail(String email) {
        log.info("Buscando usuario por email: {}", email);
        return userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con email: " + email));
    }

    @Override
    public User login(LoginDTO login) {
        User foundUser = userRepository.findByEmail(login.getEmail()).orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con email: " + login.getEmail()));

        String raw = login.getPassword();
        String stored = foundUser.getPassword();

        // Intentar BCrypt y hacer fallback a igualdad en texto plano para compatibilidad hacia atrás
        boolean matches = false;
        try {
            matches = passwordEncoder.matches(raw, stored);
        } catch (Exception ignored) {
            // Si el stored no es un hash válido, se ignora y se compara en texto plano
        }
        if (!matches) {
            matches = stored != null && stored.equals(raw);
        }

        if (matches) {
            return foundUser;
        }
        throw new IllegalArgumentException("Usuario y/o contraseña incorrecto");
    }

    @Override
    public User create(User user) {
        log.info("Creando usuario: {}", user.getEmail());

        userRepository.findByEmail(user.getEmail()).ifPresent(existing -> {
            log.warn("Intento de duplicar email: {}", user.getEmail());
            throw new IllegalArgumentException("El email ya está registrado");
        });

        userRepository.findById(user.getId()).ifPresent(existing -> {
            log.warn("Intento de crear usuario ya existente: {}", user.getEmail());
            throw new IllegalArgumentException("El usuario ya está registrado");
        });

        // Hash de contraseña si no parece ya hasheada
        if (user.getPassword() != null && !user.getPassword().isBlank() && !looksLikeBCrypt(user.getPassword())) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }

        User savedUser = userRepository.save(user);
        log.info("Usuario creado con ID: {}", savedUser.getId());
        return savedUser;
    }

    @Override
    public User update(Long id, User user) {
        log.info("Actualizando usuario ID: {}", id);
        User foundUser = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con email: " + user.getEmail()));

        if (!foundUser.getEmail().equalsIgnoreCase(user.getEmail())) {
            userRepository.findByEmail(user.getEmail()).ifPresent(other -> {
                log.warn("Email ya registrado por otro usuario: {}", user.getEmail());
                throw new IllegalArgumentException("El email ya está registrado por otro usuario");
            });
        }

        foundUser.setFullName(user.getFullName());
        foundUser.setEmail(user.getEmail());
        foundUser.setRole(user.getRole());

        // Actualizar contraseña si viene y no está vacía
        if (user.getPassword() != null && !user.getPassword().isBlank()) {
            if (looksLikeBCrypt(user.getPassword())) {
                foundUser.setPassword(user.getPassword());
            } else {
                foundUser.setPassword(passwordEncoder.encode(user.getPassword()));
            }
        }

        User updatedUser = userRepository.save(foundUser);
        log.info("Usuario actualizado ID: {}", updatedUser.getId());
        return updatedUser;
    }

    @Override
    public void delete(Long id) {
        userRepository.deleteById(id);
    }

    private boolean looksLikeBCrypt(String value) {
        // Formato típico de BCrypt: $2a$10$...
        return value != null && value.startsWith("$2");
    }
}
