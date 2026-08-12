package com.example.decoration.entity;

import lombok.Data;

@Data
public class CommissionBill {
    private Long id;
    private Long teamId;
    private String month;
    private Double total;
    private String status;
    private String settledAt;
    private String createdAt;
}
