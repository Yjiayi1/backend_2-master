package com.example.decoration.entity;

import lombok.Data;

@Data
public class ConstructionNode {
    private Long id;
    private Long orderId;
    private String name;
    private String planDate;
    private String actualDate;
    private String status;
    private String acceptanceResult;
    private String acceptanceComment;
    private Integer clientConfirmed;
    private Double paymentPercent;
    private String createdAt;
}
