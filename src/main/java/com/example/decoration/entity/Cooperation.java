package com.example.decoration.entity;

import lombok.Data;

@Data
public class Cooperation {
    private Long id;
    private Long initiatorId;
    private String initiatorRole;
    private Long targetId;
    private String targetType;
    private Long clientId;
    private Long teamId;
    private Long requirementId;
    private String message;
    private String status;
    private String createdAt;
    private String updatedAt;

    // 非数据库字段（JOIN查询）
    private String initiatorName;
    private String targetName;
    private String requirementTitle;
}
