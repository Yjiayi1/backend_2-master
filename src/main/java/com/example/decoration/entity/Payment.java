package com.example.decoration.entity;

import lombok.Data;

@Data
public class Payment {
    private Long id;
    private Long paymentPlanId;
    private Long orderId;
    private Long payerId;
    private Long receiverId;
    private Double amount;
    private String status;
    private String type;
    private Long planId;
    private String confirmedAt;
    private String createdAt;
}
