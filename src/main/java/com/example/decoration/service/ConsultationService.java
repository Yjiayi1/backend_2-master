package com.example.decoration.service;

import com.example.decoration.common.PageResult;
import com.example.decoration.entity.Consultation;
import com.example.decoration.entity.Message;

public interface ConsultationService {

    Long create(Long clientId, String targetType, Long targetId, Long requirementId, String title);

    PageResult<Consultation> list(Long userId, String role, int page, int pageSize);

    PageResult<Consultation> list(Long userId, String role, String type, String status, int page, int pageSize);

    PageResult<Message> messages(Long consultationId, int page, int pageSize);

    void sendMessage(Long consultationId, Long senderId, String content, String type, String attachments);

    void confirm(Long consultationId, Long userId, String targetType);

    void markRead(Long consultationId, Long userId);

    long unreadCount(Long userId);

    void delete(Long consultationId, Long userId, String role);
}
