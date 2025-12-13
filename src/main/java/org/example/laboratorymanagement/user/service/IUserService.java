package org.example.laboratorymanagement.user.service;

import org.example.laboratorymanagement.user.dto.*;

import java.util.List;

public interface IUserService {
    List<UserResponse> findAll();
    UserResponse findByEmail(String email);
    LoginResponse login(LoginDTO login);
    UserResponse create(UserCreateRequest user);
    UserResponse update(Long id, UserUpdateRequest user);
    void delete(Long id);
}
