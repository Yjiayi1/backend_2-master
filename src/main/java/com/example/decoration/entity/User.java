package com.example.decoration.entity;

import lombok.Data;

@Data
public class User {
    private Long id;
    private String phone;
    private String passwordHash;
    private String role;
    private String nickname;
    private String avatar;
    private String gender;
    private String region;
    private String status;
    private String createdAt;
    private String updatedAt;
}
