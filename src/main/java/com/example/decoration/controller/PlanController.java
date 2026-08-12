package com.example.decoration.controller;

import com.example.decoration.common.PageResult;
import com.example.decoration.common.RequireRole;
import com.example.decoration.common.Result;
import com.example.decoration.common.UserContext;
import com.example.decoration.entity.Plan;
import com.example.decoration.entity.PlanComment;
import com.example.decoration.entity.PlanVersion;
import com.example.decoration.service.PlanService;

import lombok.Data;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/plans")
public class PlanController {

    private final PlanService planService;

    public PlanController(PlanService planService) {
        this.planService = planService;
    }

    @PostMapping
    @RequireRole({"designer"})
    public Result<Map<String, Long>> submit(@RequestBody PlanRequest req) {
        Plan plan = new Plan();
        plan.setRequirementId(req.getRequirementId());
        plan.setDesignerId(UserContext.getUserId());
        plan.setTitle(req.getTitle());
        plan.setDescription(req.getDescription());
        plan.setPrice(req.getPrice());
        Long id = planService.submit(plan);
        return Result.success(Map.of("id", id));
    }

    @GetMapping
    public Result<PageResult<Plan>> list(
            @RequestParam Long requirementId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<Plan> result = planService.listByRequirement(requirementId, page, pageSize);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Plan> detail(@PathVariable Long id) {
        Plan plan = planService.getById(id);
        return Result.success(plan);
    }

    @PostMapping("/{id}/renderings")
    @RequireRole({"designer"})
    public Result<Void> addRenderings(@PathVariable Long id, @RequestBody ImagesRequest req) {
        planService.addRenderings(id, UserContext.getUserId(), req.getImages());
        return Result.success();
    }

    @PostMapping("/{id}/layouts")
    @RequireRole({"designer"})
    public Result<Void> addLayouts(@PathVariable Long id, @RequestBody ImagesRequest req) {
        planService.addLayouts(id, UserContext.getUserId(), req.getImages());
        return Result.success();
    }

    @PostMapping("/{id}/versions")
    @RequireRole({"designer"})
    public Result<Map<String, Long>> addVersion(@PathVariable Long id, @RequestBody VersionRequest req) {
        Long versionId = planService.addVersion(id, UserContext.getUserId(), req.getDescription(), req.getImages());
        return Result.success(Map.of("id", versionId));
    }

    @GetMapping("/{id}/versions")
    public Result<List<PlanVersion>> getVersions(@PathVariable Long id) {
        List<PlanVersion> versions = planService.getVersions(id);
        return Result.success(versions);
    }

    @PostMapping("/{id}/versions/{versionId}/comments")
    @RequireRole({"client"})
    public Result<Void> addComment(@PathVariable Long id, @PathVariable Long versionId, @RequestBody CommentRequest req) {
        planService.addComment(id, versionId, UserContext.getUserId(), req.getContent());
        return Result.success();
    }

    @GetMapping("/{id}/versions/{versionId}/comments")
    public Result<List<PlanComment>> getComments(@PathVariable Long id, @PathVariable Long versionId) {
        List<PlanComment> comments = planService.getComments(id, versionId);
        return Result.success(comments);
    }

    @PostMapping("/{id}/confirm")
    @RequireRole({"client"})
    public Result<Void> confirm(@PathVariable Long id) {
        planService.confirm(id, UserContext.getUserId());
        return Result.success();
    }

    @PostMapping("/{id}/versions/{versionId}/confirm")
    @RequireRole({"client"})
    public Result<Void> confirmVersion(@PathVariable Long id, @PathVariable Long versionId) {
        planService.confirmVersion(id, versionId, UserContext.getUserId());
        return Result.success();
    }

    @Data
    public static class PlanRequest {
        private Long requirementId;
        private String title;
        private String description;
        private Double price;
    }

    @Data
    public static class ImagesRequest {
        private List<String> images;
    }

    @Data
    public static class VersionRequest {
        private String description;
        private List<String> images;
    }

    @Data
    public static class CommentRequest {
        private String content;
    }
}
