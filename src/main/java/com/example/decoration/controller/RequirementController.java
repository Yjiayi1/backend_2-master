package com.example.decoration.controller;

import com.example.decoration.common.PageResult;
import com.example.decoration.common.RequireRole;
import com.example.decoration.common.Result;
import com.example.decoration.common.UserContext;
import com.example.decoration.entity.Requirement;
import com.example.decoration.service.RequirementService;

import lombok.Data;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/requirements")
public class RequirementController {

    private final RequirementService requirementService;

    public RequirementController(RequirementService requirementService) {
        this.requirementService = requirementService;
    }

    @PostMapping
    @RequireRole({"client"})
    public Result<Map<String, Long>> submit(@RequestBody SubmitRequest req) {
        Requirement requirement = new Requirement();
        requirement.setClientId(UserContext.getUserId());
        requirement.setArea(req.getArea());
        requirement.setHouseType(req.getHouseType());
        requirement.setStyle(req.getStyle());
        requirement.setBudgetMin(req.getBudgetMin());
        requirement.setBudgetMax(req.getBudgetMax());
        requirement.setExpectedDuration(req.getExpectedDuration());
        Long id = requirementService.submit(requirement, req.getPhotos());
        return Result.success(Map.of("id", id));
    }

    @GetMapping
    @RequireRole({"client", "designer", "team", "admin"})
    public Result<PageResult<Requirement>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long teamId) {
        PageResult<Requirement> result = requirementService.list(UserContext.getUserId(), UserContext.getRole(), status, teamId, page, pageSize);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Requirement> detail(@PathVariable Long id) {
        Requirement requirement = requirementService.getById(id);
        return Result.success(requirement);
    }

    @PutMapping("/{id}/status")
    @RequireRole({"client", "designer", "team", "admin"})
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody StatusRequest req) {
        requirementService.updateStatus(id, UserContext.getUserId(), UserContext.getRole(), req.getStatus());
        return Result.success();
    }

    @PutMapping("/{id}")
    @RequireRole({"client"})
    public Result<Void> update(@PathVariable Long id, @RequestBody SubmitRequest req) {
        Requirement requirement = new Requirement();
        requirement.setArea(req.getArea());
        requirement.setHouseType(req.getHouseType());
        requirement.setStyle(req.getStyle());
        requirement.setBudgetMin(req.getBudgetMin());
        requirement.setBudgetMax(req.getBudgetMax());
        requirement.setExpectedDuration(req.getExpectedDuration());
        requirementService.update(id, UserContext.getUserId(), requirement);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @RequireRole({"client"})
    public Result<Void> delete(@PathVariable Long id) {
        requirementService.delete(id, UserContext.getUserId());
        return Result.success();
    }

    @Data
    public static class SubmitRequest {
        private Double area;
        private String houseType;
        private List<String> photos;
        private String style;
        private Double budgetMin;
        private Double budgetMax;
        private Integer expectedDuration;
    }

    @Data
    public static class StatusRequest {
        private String status;
    }
}
