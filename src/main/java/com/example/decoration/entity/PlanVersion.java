package com.example.decoration.entity;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class PlanVersion {
    private Long id;
    private Long planId;
    private Integer versionNo;
    private String description;
    private String createdAt;
    private transient List<Map<String, String>> images;
}
