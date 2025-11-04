package org.example.laboratorymanagement.user.service;

import org.example.laboratorymanagement.user.dto.LoginDTO;
import org.example.laboratorymanagement.user.model.User;

import java.util.List;

public interface IUserService {
    List<User> findAll();
    User findByEmail(String email);
    User login(LoginDTO login);
    User create(User user);
    User update(Long id, User user);
    void delete(Long id);
}
