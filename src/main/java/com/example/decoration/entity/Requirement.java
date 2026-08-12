package com.example.decoration.entity;

import lombok.Data;

@Data
public class Requirement {
    private Long id;
    private Long clientId;
    private Double area;
    private String houseType;
    private String style;
    private Double budgetMin;
    private Double budgetMax;
    private Integer expectedDuration;
    private String status;
    private String createdAt;
}
