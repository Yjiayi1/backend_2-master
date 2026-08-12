package com.example.decoration.service;

import com.example.decoration.entity.User;

import java.util.Map;

public interface UserService {

    Map<String, Object> register(String phone, String password, String code, String role);

    Map<String, Object> login(String phone, String password);

    void logout(Long userId);

    void changePassword(Long userId, String oldPassword, String newPassword);

    User getProfile(Long userId);

    void updateProfile(User user);
}
