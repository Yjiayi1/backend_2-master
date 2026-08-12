package com.example.decoration.entity;

import lombok.Data;

@Data
public class DesignerProfile {
    private Long userId;
    private String bio;
    private String skills;
    private Double rating;
}
