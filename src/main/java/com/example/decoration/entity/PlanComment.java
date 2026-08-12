package com.example.decoration.entity;

import lombok.Data;

@Data
public class PlanComment {
    private Long id;
    private Long planVersionId;
    private Long clientId;
    private String content;
    private String createdAt;

    // 非数据库字段
    private String clientName;
}
