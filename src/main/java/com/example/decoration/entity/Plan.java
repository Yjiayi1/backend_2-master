package com.example.decoration.entity;

import lombok.Data;

@Data
public class Plan {
    private Long id;
    private Long requirementId;
    private Long designerId;
    private String title;
    private String description;
    private Double price;
    private String status;
    private Long finalVersionId;
    private String createdAt;
    private String updatedAt;
}
