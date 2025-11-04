package org.example.laboratorymanagement.user.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.laboratorymanagement.user.dto.LoginDTO;
import org.example.laboratorymanagement.user.model.User;
import org.example.laboratorymanagement.user.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/user")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginDTO login) {
        return ResponseEntity.ok(userService.login(login));
    }

    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        log.info("[GET] Listar usuarios");
        return ResponseEntity.ok(userService.findAll());
    }

    @GetMapping("/{email}")
    public ResponseEntity<User> getUserByEmail(@PathVariable String email) {
        log.info("[GET] Obtener usuario email: {}", email);
        return ResponseEntity.ok(userService.findByEmail(email));
    }

    @PostMapping
    public ResponseEntity<User> createUser(@Valid @RequestBody User user) {
        log.info("[POST] Crear usuario: {}", user.getEmail());
        User createdUser = userService.create(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
    }

    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(@PathVariable Integer id, @Valid @RequestBody User user) {
        log.info("[PUT] Actualizar usuario ID: {}", id);
        return ResponseEntity.ok(userService.update(id, user));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Integer id) {
        log.info("[DELETE] Eliminar usuario ID: {}", id);
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
