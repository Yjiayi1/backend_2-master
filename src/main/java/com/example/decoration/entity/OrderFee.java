package com.example.decoration.entity;

import lombok.Data;

@Data
public class OrderFee {
    private Long id;
    private Long orderId;
    private Double baseFee;
    private Double supervisionFee;
    private Double designerCommission;
    private Double teamCommission;
    private Double totalFee;
    private String calculatedAt;
}
