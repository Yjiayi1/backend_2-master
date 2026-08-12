package com.example.decoration.entity;

import lombok.Data;

@Data
public class TeamDeposit {
    private Long id;
    private Long teamId;
    private Double amount;
    private String status;
    private String createdAt;
    private String updatedAt;
}
