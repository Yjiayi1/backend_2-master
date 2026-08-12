package com.example.decoration.service.impl;

import com.example.decoration.common.BusinessException;
import com.example.decoration.common.ErrorCode;
import com.example.decoration.common.PageResult;
import com.example.decoration.entity.Consultation;
import com.example.decoration.entity.Message;
import com.example.decoration.mapper.ConsultationMapper;
import com.example.decoration.mapper.MessageMapper;
import com.example.decoration.service.ConsultationService;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ConsultationServiceImpl implements ConsultationService {

    private final ConsultationMapper consultationMapper;
    private final MessageMapper messageMapper;

    public ConsultationServiceImpl(ConsultationMapper consultationMapper, MessageMapper messageMapper) {
        this.consultationMapper = consultationMapper;
        this.messageMapper = messageMapper;
    }

    @Override
    public Long create(Long clientId, String targetType, Long targetId, Long requirementId, String title) {
        Consultation consultation = new Consultation();
        consultation.setClientId(clientId);
        consultation.setTargetType(targetType);
        consultation.setTargetId(targetId);
        consultation.setRequirementId(requirementId);
        consultation.setTitle(title);
        consultation.setStatus("open");
        consultationMapper.insert(consultation);
        return consultation.getId();
    }

    @Override
    public PageResult<Consultation> list(Long userId, String role, int page, int pageSize) {
        return list(userId, role, null, null, page, pageSize);
    }

    @Override
    public PageResult<Consultation> list(Long userId, String role, String type, String status, int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        List<Consultation> list = consultationMapper.findByCondition(userId, role, type, status, offset, pageSize);
        for (Consultation c : list) {
            c.setUnreadCount(messageMapper.countUnreadByConsultationId(c.getId(), userId));
        }
        long total = consultationMapper.countByCondition(userId, role, type, status);
        return PageResult.of(list, total, page, pageSize);
    }

    @Override
    public PageResult<Message> messages(Long consultationId, int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        List<Message> list = messageMapper.findByConsultationId(consultationId, offset, pageSize);
        long total = messageMapper.countByConsultationId(consultationId);
        return PageResult.of(list, total, page, pageSize);
    }

    @Override
    public void sendMessage(Long consultationId, Long senderId, String content, String type, String attachments) {
        Consultation consultation = consultationMapper.findById(consultationId);
        if (consultation == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "咨询不存在");
        }
        Message message = new Message();
        message.setConsultationId(consultationId);
        message.setSenderId(senderId);
        message.setContent(content);
        message.setType(type != null ? type : "text");
        message.setAttachments(attachments);
        message.setIsRead(false);
        messageMapper.insert(message);
    }

    @Override
    public void confirm(Long consultationId, Long userId, String targetType) {
        Consultation consultation = consultationMapper.findById(consultationId);
        if (consultation == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "咨询不存在");
        }
        if (!consultation.getClientId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权操作");
        }
        consultationMapper.updateStatus(consultationId, "confirmed");
    }

    @Override
    public void markRead(Long consultationId, Long userId) {
        messageMapper.markReadByConsultation(consultationId, userId);
    }

    @Override
    public long unreadCount(Long userId) {
        return messageMapper.countUnread(userId);
    }

    @Override
    public void delete(Long consultationId, Long userId, String role) {
        Consultation consultation = consultationMapper.findById(consultationId);
        if (consultation == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "咨询不存在");
        }
        boolean isOwner = consultation.getClientId().equals(userId) || consultation.getTargetId().equals(userId);
        if (!isOwner) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权删除该咨询");
        }
        messageMapper.deleteByConsultationId(consultationId);
        consultationMapper.deleteById(consultationId);
    }
}
