package org.example.laboratorymanagement.user.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.example.laboratorymanagement.user.dto.*;
import org.example.laboratorymanagement.user.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Slf4j
@RestController
@RequestMapping("/api/user")
@Tag(
        name = "Usuarios",
        description = "Operaciones relacionadas con la gestión y autenticación de usuarios"
)
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(
            summary = "Login de usuario",
            description = "Autentica un usuario mediante email y contraseña",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Login exitoso",
                            content = @Content(schema = @Schema(implementation = LoginResponse.class))
                    ),
                    @ApiResponse(responseCode = "401", description = "Credenciales inválidas"),
                    @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos")
            }
    )
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginDTO login) {
        return ResponseEntity.ok(userService.login(login));
    }

    @Operation(
            summary = "Listar usuarios",
            description = "Obtiene la lista completa de usuarios registrados",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Lista de usuarios",
                            content = @Content(schema = @Schema(implementation = UserResponse.class))
                    )
            }
    )
    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        log.info("[GET] Listar usuarios");
        return ResponseEntity.ok(userService.findAll());
    }

    @Operation(
            summary = "Obtener usuario por email",
            description = "Busca un usuario a partir de su email",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Usuario encontrado",
                            content = @Content(schema = @Schema(implementation = UserResponse.class))
                    ),
                    @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
            }
    )
    @GetMapping("/{email}")
    public ResponseEntity<UserResponse> getUserByEmail(
            @Parameter(description = "Email del usuario", example = "usuario@email.com")
            @PathVariable String email
    ) {
        log.info("[GET] Obtener usuario email: {}", email);
        return ResponseEntity.ok(userService.findByEmail(email));
    }

    @Operation(
            summary = "Crear usuario",
            description = "Registra un nuevo usuario en el sistema",
            responses = {
                    @ApiResponse(
                            responseCode = "201",
                            description = "Usuario creado correctamente",
                            content = @Content(schema = @Schema(implementation = UserResponse.class))
                    ),
                    @ApiResponse(responseCode = "400", description = "Datos inválidos")
            }
    )
    @PostMapping
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody UserCreateRequest user) {
        log.info("[POST] Crear usuario: {}", user.getEmail());
        UserResponse createdUser = userService.create(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
    }

    @Operation(
            summary = "Actualizar usuario",
            description = "Actualiza los datos de un usuario existente",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Usuario actualizado",
                            content = @Content(schema = @Schema(implementation = UserResponse.class))
                    ),
                    @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
            }
    )
    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @Parameter(description = "ID del usuario", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody UserUpdateRequest user
    ) {
        log.info("[PUT] Actualizar usuario ID: {}", id);
        return ResponseEntity.ok(userService.update(id, user));
    }

    @Operation(
            summary = "Eliminar usuario",
            description = "Elimina un usuario por su ID",
            responses = {
                    @ApiResponse(responseCode = "204", description = "Usuario eliminado"),
                    @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
            }
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            @Parameter(description = "ID del usuario", example = "1")
            @PathVariable Long id
    ) {
        log.info("[DELETE] Eliminar usuario ID: {}", id);
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
