package com.example.decoration.entity;

import lombok.Data;

@Data
public class OrderMessage {
    private Long id;
    private Long orderId;
    private Long senderId;
    private String content;
    private String createdAt;

    private String senderName;
    private String senderAvatar;
}
