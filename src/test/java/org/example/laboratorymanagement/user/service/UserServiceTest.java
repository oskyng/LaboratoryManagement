package org.example.laboratorymanagement.user.service;

import org.example.laboratorymanagement.exception.ResourceNotFoundException;
import org.example.laboratorymanagement.user.dto.LoginDTO;
import org.example.laboratorymanagement.user.model.Role;
import org.example.laboratorymanagement.user.model.User;
import org.example.laboratorymanagement.user.repository.IUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    IUserRepository repository;

    @InjectMocks
    UserService service;

    private User user;

    @BeforeEach
    void setup() {
        Role role = new Role();
        role.setId(1L);
        role.setName("ADMIN");

        user = new User();
        user.setId(1L);
        user.setFullName("John Doe");
        user.setEmail("john@example.com");
        user.setPassword("secret");
        user.setRole(role);
    }

    @Test
    void findAll_returnsList() {
        when(repository.findAll()).thenReturn(List.of(user));
        assertEquals(1, service.findAll().size());
    }

    @Test
    void findByEmail_found() {
        when(repository.findByEmail("john@example.com")).thenReturn(Optional.of(user));
        User found = service.findByEmail("john@example.com");
        assertEquals("john@example.com", found.getEmail());
    }

    @Test
    void findByEmail_notFound_throws() {
        when(repository.findByEmail("x@example.com")).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.findByEmail("x@example.com"));
    }

    @Test
    void login_ok() {
        LoginDTO login = new LoginDTO();
        login.setEmail("john@example.com");
        login.setPassword("secret");
        when(repository.findByEmail("john@example.com")).thenReturn(Optional.of(user));
        User logged = service.login(login);
        assertEquals(1L, logged.getId());
    }

    @Test
    void login_wrongPassword_throws() {
        LoginDTO login = new LoginDTO();
        login.setEmail("john@example.com");
        login.setPassword("wrong");
        when(repository.findByEmail("john@example.com")).thenReturn(Optional.of(user));
        assertThrows(IllegalArgumentException.class, () -> service.login(login));
    }

    @Test
    void login_userNotFound_throws() {
        LoginDTO login = new LoginDTO();
        login.setEmail("no@example.com");
        login.setPassword("x");
        when(repository.findByEmail("no@example.com")).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.login(login));
    }

    @Test
    void create_ok() {
        when(repository.findByEmail("john@example.com")).thenReturn(Optional.empty());
        when(repository.findById(1L)).thenReturn(Optional.empty());
        when(repository.save(user)).thenReturn(user);
        User created = service.create(user);
        assertEquals(1L, created.getId());
    }

    @Test
    void create_emailDuplicado_throws() {
        when(repository.findByEmail("john@example.com")).thenReturn(Optional.of(user));
        assertThrows(IllegalArgumentException.class, () -> service.create(user));
        verify(repository, never()).save(any());
    }

    @Test
    void create_idDuplicado_throws() {
        when(repository.findByEmail("john@example.com")).thenReturn(Optional.empty());
        when(repository.findById(1L)).thenReturn(Optional.of(user));
        assertThrows(IllegalArgumentException.class, () -> service.create(user));
        verify(repository, never()).save(any());
    }

    @Test
    void update_ok_and_changeFields() {
        User payload = new User();
        payload.setFullName("Jane");
        payload.setEmail("jane@example.com");
        payload.setRole(user.getRole());

        when(repository.findById(1L)).thenReturn(Optional.of(user));
        when(repository.findByEmail("jane@example.com")).thenReturn(Optional.empty());
        when(repository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        User updated = service.update(1L, payload);
        assertEquals("Jane", updated.getFullName());
        assertEquals("jane@example.com", updated.getEmail());
    }

    @Test
    void update_userNotFound_throws() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.update(1L, user));
    }

    @Test
    void update_emailAlreadyUsed_throws() {
        User payload = new User();
        payload.setFullName("Jane");
        payload.setEmail("used@example.com");
        payload.setRole(user.getRole());

        when(repository.findById(1L)).thenReturn(Optional.of(user));
        when(repository.findByEmail("used@example.com")).thenReturn(Optional.of(new User()));

        assertThrows(IllegalArgumentException.class, () -> service.update(1L, payload));
    }

    @Test
    void delete_callsRepository() {
        service.delete(5L);
        verify(repository).deleteById(5L);
    }
}
