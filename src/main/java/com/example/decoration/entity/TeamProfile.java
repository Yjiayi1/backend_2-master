package com.example.decoration.entity;

import lombok.Data;

@Data
public class TeamProfile {
    private Long userId;
    private String companyName;
    private String description;
    private String slogan;
    private String city;
    private Integer teamSize;
    private Integer caseCount;
    private Boolean published;
}
