package com.example.decoration.entity;

import lombok.Data;

@Data
public class Message {
    private Long id;
    private Long consultationId;
    private Long senderId;
    private String content;
    private String type;
    private String attachments;
    private Boolean isRead;
    private String createdAt;

    // 非数据库字段
    private String senderName;
    private String senderAvatar;
}
