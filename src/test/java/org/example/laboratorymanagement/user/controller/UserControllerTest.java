package org.example.laboratorymanagement.user.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.laboratorymanagement.exception.GlobalExceptionHandler;
import org.example.laboratorymanagement.exception.ResourceNotFoundException;
import org.example.laboratorymanagement.user.dto.LoginDTO;
import org.example.laboratorymanagement.user.model.Role;
import org.example.laboratorymanagement.user.model.User;
import org.example.laboratorymanagement.user.service.UserService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = UserController.class)
@Import(GlobalExceptionHandler.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    private User buildUser() {
        Role role = new Role();
        role.setId(1L);
        role.setName("ADMIN");

        User user = new User();
        user.setId(1L);
        user.setFullName("John Doe");
        user.setEmail("john@example.com");
        user.setPassword("secret");
        user.setRole(role);
        return user;
    }

    @Test
    void login_ok() throws Exception {
        LoginDTO login = new LoginDTO();
        login.setEmail("john@example.com");
        login.setPassword("secret");

        given(userService.login(any(LoginDTO.class))).willReturn(buildUser());

        mockMvc.perform(post("/api/user/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    void getAllUsers_ok() throws Exception {
        given(userService.findAll()).willReturn(List.of(buildUser()));

        mockMvc.perform(get("/api/user"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    void getUserByEmail_ok() throws Exception {
        given(userService.findByEmail("john@example.com")).willReturn(buildUser());

        mockMvc.perform(get("/api/user/john@example.com"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    void getUserByEmail_notFound_mapsTo404() throws Exception {
        Mockito.doThrow(new ResourceNotFoundException("no existe"))
                .when(userService).findByEmail("missing@example.com");

        mockMvc.perform(get("/api/user/missing@example.com"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createUser_created() throws Exception {
        User payload = buildUser();
        given(userService.create(any(User.class))).willReturn(payload);

        Map<String, Object> body = new HashMap<>();
        body.put("fullName", "John Doe");
        body.put("email", "john@example.com");
        body.put("password", "secret");
        body.put("role", payload.getRole());
        String jsonBody = objectMapper.writeValueAsString(body);

        mockMvc.perform(post("/api/user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    void createUser_validationError_badRequest() throws Exception {
        User invalid = new User();
        invalid.setFullName("A"); // too short
        invalid.setEmail("bad"); // invalid email
        // missing password and role

        mockMvc.perform(post("/api/user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateUser_ok() throws Exception {
        User payload = buildUser();
        given(userService.update(eq(1L), any(User.class))).willReturn(payload);

        Map<String, Object> body = new HashMap<>();
        body.put("fullName", "John Doe");
        body.put("email", "john@example.com");
        body.put("password", "secret");
        body.put("role", payload.getRole());
        String jsonBody = objectMapper.writeValueAsString(body);

        mockMvc.perform(put("/api/user/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    void deleteUser_noContent() throws Exception {
        mockMvc.perform(delete("/api/user/5"))
                .andExpect(status().isNoContent());
    }
}
