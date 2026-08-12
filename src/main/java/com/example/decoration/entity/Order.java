package com.example.decoration.entity;

import lombok.Data;

@Data
public class Order {
    private Long id;
    private Long cooperationId;
    private Long clientId;
    private Long planId;
    private Long teamId;
    private Long requirementId;
    private String status;
    private String createdAt;
    private String updatedAt;
}
