package com.example.decoration.entity;

import lombok.Data;

@Data
public class Issue {
    private Long id;
    private Long orderId;
    private Long clientId;
    private String content;
    private String status;
    private String reply;
    private String createdAt;
    private String updatedAt;
}
