package com.example.decoration.entity;

import lombok.Data;

@Data
public class DesignerDeposit {
    private Long id;
    private Long designerId;
    private Double amount;
    private String status;
    private String createdAt;
    private String updatedAt;
}
