package com.example.decoration.controller;

import com.example.decoration.common.PageResult;
import com.example.decoration.common.RequireRole;
import com.example.decoration.common.Result;
import com.example.decoration.common.UserContext;
import com.example.decoration.entity.Requirement;
import com.example.decoration.entity.Work;
import com.example.decoration.service.DesignerWorkService;
import com.example.decoration.service.RequirementService;

import lombok.Data;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/designer")
public class DesignerController {

    private final DesignerWorkService designerWorkService;
    private final RequirementService requirementService;

    public DesignerController(DesignerWorkService designerWorkService, RequirementService requirementService) {
        this.designerWorkService = designerWorkService;
        this.requirementService = requirementService;
    }

    @PostMapping("/works")
    @RequireRole({"designer"})
    public Result<Map<String, Long>> createWork(@RequestBody WorkRequest req) {
        Work work = new Work();
        work.setDesignerId(UserContext.getUserId());
        work.setTitle(req.getTitle());
        work.setCover(req.getCover());
        work.setStyle(req.getStyle());
        work.setHouseType(req.getHouseType());
        work.setArea(req.getArea());
        work.setDescription(req.getDescription());
        work.setStatus("published");
        Long id = designerWorkService.create(work, req.getImages());
        return Result.success(Map.of("id", id));
    }

    @PostMapping("/works/draft")
    @RequireRole({"designer"})
    public Result<Map<String, Long>> saveDraft(@RequestBody WorkRequest req) {
        Work work = new Work();
        work.setDesignerId(UserContext.getUserId());
        work.setTitle(req.getTitle());
        work.setCover(req.getCover());
        work.setStyle(req.getStyle());
        work.setHouseType(req.getHouseType());
        work.setArea(req.getArea());
        work.setDescription(req.getDescription());
        work.setStatus("draft");
        Long id = designerWorkService.create(work, req.getImages());
        return Result.success(Map.of("id", id));
    }

    @PutMapping("/works/{id}")
    @RequireRole({"designer"})
    public Result<Void> updateWork(@PathVariable Long id, @RequestBody WorkRequest req) {
        Work work = new Work();
        work.setId(id);
        work.setDesignerId(UserContext.getUserId());
        work.setTitle(req.getTitle());
        work.setCover(req.getCover());
        work.setStyle(req.getStyle());
        work.setHouseType(req.getHouseType());
        work.setArea(req.getArea());
        work.setDescription(req.getDescription());
        work.setStatus(req.getStatus() != null ? req.getStatus() : "published");
        designerWorkService.update(work, req.getImages());
        return Result.success();
    }

    @DeleteMapping("/works/{id}")
    @RequireRole({"designer"})
    public Result<Void> deleteWork(@PathVariable Long id) {
        designerWorkService.delete(id, UserContext.getUserId());
        return Result.success();
    }

    @PutMapping("/works/{id}/tags")
    @RequireRole({"designer"})
    public Result<Void> updateTags(@PathVariable Long id, @RequestBody TagsRequest req) {
        designerWorkService.updateTags(id, UserContext.getUserId(), req.getTags());
        return Result.success();
    }

    @GetMapping("/works")
    @RequireRole({"designer"})
    public Result<PageResult<Work>> myWorks(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<Work> result = designerWorkService.myWorks(UserContext.getUserId(), page, pageSize);
        return Result.success(result);
    }

    @GetMapping("/requirements")
    @RequireRole({"designer"})
    public Result<PageResult<Requirement>> requirements(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<Requirement> result = requirementService.list(UserContext.getUserId(), "designer", page, pageSize);
        return Result.success(result);
    }

    @Data
    public static class WorkRequest {
        private String title;
        private String cover;
        private List<String> images;
        private String style;
        private String houseType;
        private Double area;
        private String description;
        private String status;
    }

    @Data
    public static class TagsRequest {
        private List<String> tags;
    }
}
