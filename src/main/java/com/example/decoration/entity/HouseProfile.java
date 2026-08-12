package com.example.decoration.entity;

import lombok.Data;

@Data
public class HouseProfile {
    private Long id;
    private Long userId;
    private String address;
    private Double area;
    private String houseType;
    private String floor;
    private Boolean hasElevator;
    private String decorationStatus;
    private String createdAt;
    private String updatedAt;
}
