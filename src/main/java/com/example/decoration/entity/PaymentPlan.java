package com.example.decoration.entity;

import lombok.Data;

@Data
public class PaymentPlan {
    private Long id;
    private Long orderId;
    private Long nodeId;
    private String phase;
    private Double amount;
    private String status;
    private String createdAt;
    // non-DB: joined from construction_nodes
    private String nodeName;
}
