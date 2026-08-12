package com.example.decoration.controller;

import com.example.decoration.common.PageResult;
import com.example.decoration.common.RequireRole;
import com.example.decoration.common.Result;
import com.example.decoration.common.UserContext;
import com.example.decoration.entity.Requirement;
import com.example.decoration.entity.TeamProfile;
import com.example.decoration.mapper.*;
import com.example.decoration.service.RequirementService;

import lombok.Data;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/teams")
public class TeamController {

    private final TeamProfileMapper teamProfileMapper;
    private final TeamTagMapper teamTagMapper;
    private final TeamCaseMapper teamCaseMapper;
    private final TeamCaseImageMapper teamCaseImageMapper;
    private final RequirementService requirementService;

    public TeamController(TeamProfileMapper teamProfileMapper, TeamTagMapper teamTagMapper, TeamCaseMapper teamCaseMapper, TeamCaseImageMapper teamCaseImageMapper, RequirementService requirementService) {
        this.teamProfileMapper = teamProfileMapper;
        this.teamTagMapper = teamTagMapper;
        this.teamCaseMapper = teamCaseMapper;
        this.teamCaseImageMapper = teamCaseImageMapper;
        this.requirementService = requirementService;
    }

    @GetMapping
    public Result<PageResult<Map<String, Object>>> listTeams(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        int offset = (page - 1) * pageSize;
        List<TeamProfile> profiles = teamProfileMapper.findPublished(offset, pageSize);
        long total = teamProfileMapper.countPublished();

        List<Map<String, Object>> list = profiles.stream().map(p -> {
            Map<String, Object> item = new HashMap<>();
            item.put("id", p.getUserId());
            item.put("companyName", p.getCompanyName());
            item.put("description", p.getDescription());
            item.put("slogan", p.getSlogan());
            item.put("city", p.getCity());
            item.put("teamSize", p.getTeamSize());
            item.put("caseCount", p.getCaseCount());
            item.put("tags", teamTagMapper.findByTeamId(p.getUserId()));
            return item;
        }).toList();

        return Result.success(PageResult.of(list, total, page, pageSize));
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> getTeamInfo(@PathVariable Long id) {
        TeamProfile profile = teamProfileMapper.findByUserId(id);
        List<String> tags = teamTagMapper.findByTeamId(id);
        Map<String, Object> data = new java.util.HashMap<>();
        data.put("profile", profile);
        data.put("tags", tags);
        return Result.success(data);
    }

    @PutMapping("/{id}")
    @RequireRole({"team"})
    public Result<Void> updateTeamInfo(@PathVariable Long id, @RequestBody TeamProfile profile) {
        profile.setUserId(id);
        TeamProfile existing = teamProfileMapper.findByUserId(id);
        if (existing == null) {
            teamProfileMapper.insert(profile);
        } else {
            teamProfileMapper.update(profile);
        }
        return Result.success();
    }

    @PutMapping("/{id}/tags")
    @RequireRole({"team"})
    public Result<Void> updateTags(@PathVariable Long id, @RequestBody TagsRequest req) {
        teamTagMapper.deleteByTeamId(id);
        if (req.getTags() != null) {
            for (String tag : req.getTags()) {
                teamTagMapper.insert(id, tag);
            }
        }
        return Result.success();
    }

    @PostMapping("/{id}/cases")
    @RequireRole({"team"})
    public Result<Map<String, Object>> addCase(@PathVariable Long id, @RequestBody CaseRequest req) {
        teamCaseMapper.insert(id, req.getTitle(), req.getDescription());
        Long caseId = teamCaseMapper.lastInsertId();
        if (req.getImages() != null) {
            for (int i = 0; i < req.getImages().size(); i++) {
                teamCaseImageMapper.insert(caseId, req.getImages().get(i), i);
            }
        }
        return Result.success(Map.of("id", caseId));
    }

    @GetMapping("/{id}/cases")
    public Result<List<Map<String, Object>>> getCases(@PathVariable Long id) {
        List<Map<String, Object>> cases = teamCaseMapper.findByTeamId(id);
        cases.forEach(c -> {
            Long caseId = ((Number) c.get("id")).longValue();
            c.put("images", teamCaseImageMapper.findByCaseId(caseId));
        });
        return Result.success(cases);
    }

    @PutMapping("/{id}/cases/{caseId}")
    @RequireRole({"team"})
    public Result<Void> updateCase(@PathVariable Long id, @PathVariable Long caseId, @RequestBody CaseRequest req) {
        Map<String, Object> existing = teamCaseMapper.findById(caseId);
        if (existing == null) {
            return Result.error(404, "案例不存在");
        }
        teamCaseMapper.update(caseId, req.getTitle(), req.getDescription());
        if (req.getImages() != null) {
            teamCaseImageMapper.deleteByCaseId(caseId);
            for (int i = 0; i < req.getImages().size(); i++) {
                teamCaseImageMapper.insert(caseId, req.getImages().get(i), i);
            }
        }
        return Result.success();
    }

    @DeleteMapping("/{id}/cases/{caseId}")
    @RequireRole({"team"})
    public Result<Void> deleteCase(@PathVariable Long id, @PathVariable Long caseId) {
        Map<String, Object> existing = teamCaseMapper.findById(caseId);
        if (existing == null) {
            return Result.error(404, "案例不存在");
        }
        teamCaseImageMapper.deleteByCaseId(caseId);
        teamCaseMapper.deleteById(caseId);
        return Result.success();
    }

    @GetMapping("/requirements")
    @RequireRole({"team"})
    public Result<PageResult<Requirement>> requirements(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<Requirement> result = requirementService.list(UserContext.getUserId(), "team", page, pageSize);
        return Result.success(result);
    }

    @Data
    public static class TagsRequest {
        private List<String> tags;
    }

    @Data
    public static class CaseRequest {
        private String title;
        private String description;
        private List<String> images;
    }
}
