package com.example.decoration.controller;

import com.example.decoration.common.PageResult;
import com.example.decoration.common.RequireRole;
import com.example.decoration.common.Result;
import com.example.decoration.common.UserContext;
import com.example.decoration.entity.Consultation;
import com.example.decoration.entity.Message;
import com.example.decoration.service.ConsultationService;

import lombok.Data;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/consultations")
public class ConsultationController {

    private final ConsultationService consultationService;

    public ConsultationController(ConsultationService consultationService) {
        this.consultationService = consultationService;
    }

    @PostMapping
    @RequireRole({"client", "designer", "team"})
    public Result<Map<String, Long>> create(@RequestBody CreateConsultationRequest req) {
        Long id = consultationService.create(UserContext.getUserId(), req.getTargetType(), req.getTargetId(), req.getRequirementId(), req.getTitle());
        return Result.success(Map.of("id", id));
    }

    @GetMapping
    @RequireRole({"client", "designer", "team"})
    public Result<PageResult<Consultation>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status) {
        PageResult<Consultation> result = consultationService.list(UserContext.getUserId(), UserContext.getRole(), type, status, page, pageSize);
        return Result.success(result);
    }

    @GetMapping("/{id}/messages")
    public Result<PageResult<Message>> messages(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<Message> result = consultationService.messages(id, page, pageSize);
        return Result.success(result);
    }

    @PostMapping("/{id}/messages")
    @RequireRole({"client", "designer", "team"})
    public Result<Void> sendMessage(@PathVariable Long id, @RequestBody SendMessageRequest req) {
        consultationService.sendMessage(id, UserContext.getUserId(), req.getContent(), req.getType(), req.getAttachments());
        return Result.success();
    }

    @PostMapping("/{id}/confirm")
    @RequireRole({"client"})
    public Result<Void> confirm(@PathVariable Long id, @RequestBody ConfirmRequest req) {
        consultationService.confirm(id, UserContext.getUserId(), req.getTargetType());
        return Result.success();
    }

    @PutMapping("/{id}/read")
    @RequireRole({"client", "designer", "team"})
    public Result<Void> markRead(@PathVariable Long id) {
        consultationService.markRead(id, UserContext.getUserId());
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @RequireRole({"client", "designer", "team"})
    public Result<Void> delete(@PathVariable Long id) {
        consultationService.delete(id, UserContext.getUserId(), UserContext.getRole());
        return Result.success();
    }

    @GetMapping("/unread-count")
    @RequireRole({"client", "designer", "team"})
    public Result<Map<String, Long>> unreadCount() {
        long count = consultationService.unreadCount(UserContext.getUserId());
        return Result.success(Map.of("count", count));
    }

    @Data
    public static class CreateConsultationRequest {
        private String targetType;
        private Long targetId;
        private Long requirementId;
        private String title;
    }

    @Data
    public static class SendMessageRequest {
        private String content;
        private String type;
        private String attachments;
    }

    @Data
    public static class ConfirmRequest {
        private String targetType;
    }
}
