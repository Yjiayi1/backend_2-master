package com.example.decoration.entity;

import lombok.Data;

@Data
public class Consultation {
    private Long id;
    private Long clientId;
    private String targetType;
    private Long targetId;
    private Long requirementId;
    private String title;
    private String status;
    private String createdAt;

    // 非数据库字段
    private String targetName;
    private String clientName;
    private Long unreadCount;
}
