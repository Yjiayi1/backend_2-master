package com.example.decoration.entity;

import lombok.Data;

@Data
public class DesignerCommissionBill {
    private Long id;
    private Long designerId;
    private String month;
    private Double total;
    private String status;
    private String settledAt;
    private String createdAt;
}
