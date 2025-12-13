package org.example.laboratorymanagement.user.service;

import org.example.laboratorymanagement.exception.ResourceNotFoundException;
import org.example.laboratorymanagement.user.dto.*;
import org.example.laboratorymanagement.user.model.Role;
import org.example.laboratorymanagement.user.model.User;
import org.example.laboratorymanagement.user.repository.IRolRepository;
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
    @Mock
    IRolRepository rolRepository;

    @InjectMocks
    UserService service;

    private User user;
    private Role role;

    @BeforeEach
    void setup() {
        role = new Role();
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
        List<UserResponse> list = service.findAll();
        assertEquals(1, list.size());
        assertEquals("john@example.com", list.get(0).getEmail());
    }

    @Test
    void findByEmail_found() {
        when(repository.findByEmail("john@example.com")).thenReturn(Optional.of(user));
        UserResponse found = service.findByEmail("john@example.com");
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
        LoginResponse logged = service.login(login);
        assertEquals(1L, logged.getId());
        assertEquals("ADMIN", logged.getRole());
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
        when(rolRepository.findByName("ADMIN")).thenReturn(Optional.of(role));
        when(repository.save(any(User.class))).thenAnswer(i -> {
            User u = i.getArgument(0);
            u.setId(1L);
            return u;
        });

        UserCreateRequest req = new UserCreateRequest();
        req.setFullName("John Doe");
        req.setEmail("john@example.com");
        req.setPassword("secret");
        req.setRole("ADMIN");

        UserResponse created = service.create(req);
        assertEquals(1L, created.getId());
        assertEquals("ADMIN", created.getRole());
    }

    @Test
    void create_emailDuplicado_throws() {
        when(repository.findByEmail("john@example.com")).thenReturn(Optional.of(user));
        UserCreateRequest req = new UserCreateRequest();
        req.setFullName("John Doe");
        req.setEmail("john@example.com");
        req.setPassword("secret");
        req.setRole("ADMIN");
        assertThrows(IllegalArgumentException.class, () -> service.create(req));
        verify(repository, never()).save(any());
    }

    @Test
    void update_ok_and_changeFields() {
        when(repository.findById(1L)).thenReturn(Optional.of(user));
        when(repository.findByEmail("jane@example.com")).thenReturn(Optional.empty());
        when(rolRepository.findByName("ADMIN")).thenReturn(Optional.of(role));
        when(repository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        UserUpdateRequest payload = new UserUpdateRequest();
        payload.setFullName("Jane");
        payload.setEmail("jane@example.com");

        UserResponse updated = service.update(1L, payload);
        assertEquals("Jane", updated.getFullName());
        assertEquals("jane@example.com", updated.getEmail());
    }

    @Test
    void update_userNotFound_throws() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.update(1L, new UserUpdateRequest()));
    }

    @Test
    void update_emailAlreadyUsed_throws() {
        when(repository.findById(1L)).thenReturn(Optional.of(user));
        when(repository.findByEmail("used@example.com")).thenReturn(Optional.of(new User()));

        UserUpdateRequest payload = new UserUpdateRequest();
        payload.setEmail("used@example.com");

        assertThrows(IllegalArgumentException.class, () -> service.update(1L, payload));
    }

    @Test
    void delete_callsRepository() {
        service.delete(5L);
        verify(repository).deleteById(5L);
    }
}
