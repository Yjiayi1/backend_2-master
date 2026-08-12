package com.example.decoration.entity;

import lombok.Data;

import java.util.List;

@Data
public class Work {
    private Long id;
    private Long designerId;
    private String title;
    private String cover;
    private String style;
    private String houseType;
    private Double area;
    private String description;
    private String status;
    private String reviewStatus;
    private String rejectReason;
    private Integer isTakedown;
    private String takedownReason;
    private String createdAt;
    private String updatedAt;

    // 非数据库字段
    private String designerName;
    private Boolean favorite;
    private List<String> images;
}
