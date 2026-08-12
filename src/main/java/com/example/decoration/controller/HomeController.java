package com.example.decoration.controller;

import com.example.decoration.common.RequireRole;
import com.example.decoration.common.Result;
import com.example.decoration.common.UserContext;
import com.example.decoration.mapper.*;

import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/home")
public class HomeController {

    private final WorkMapper workMapper;
    private final ConsultationMapper consultationMapper;
    private final OrderMapper orderMapper;

    public HomeController(WorkMapper workMapper, ConsultationMapper consultationMapper, OrderMapper orderMapper) {
        this.workMapper = workMapper;
        this.consultationMapper = consultationMapper;
        this.orderMapper = orderMapper;
    }

    @GetMapping("/client")
    @RequireRole({"client"})
    public Result<Map<String, Object>> clientHome() {
        Map<String, Object> data = new HashMap<>();
        data.put("recommendDesigns", workMapper.findByCondition(null, null, null, null, null, 0, 6));
        return Result.success(data);
    }

    @GetMapping("/designer")
    @RequireRole({"designer"})
    public Result<Map<String, Object>> designerHome() {
        Long userId = UserContext.getUserId();
        Map<String, Object> data = new HashMap<>();
        data.put("pendingConsultations", consultationMapper.countOpenByTarget("designer", userId));
        data.put("worksCount", workMapper.countByDesignerId(userId));
        data.put("publishedCount", workMapper.countPublishedByDesignerId(userId));
        return Result.success(data);
    }

    @GetMapping("/team")
    @RequireRole({"team"})
    public Result<Map<String, Object>> teamHome() {
        Long userId = UserContext.getUserId();
        Map<String, Object> data = new HashMap<>();
        data.put("pendingConsultations", consultationMapper.countOpenByTarget("team", userId));
        data.put("inProgressProjects", orderMapper.countInProgressByTeamId(userId));
        data.put("pendingPlanProjects", orderMapper.countByTeamIdAndStatus(userId, "pending_team"));
        return Result.success(data);
    }

    @GetMapping("/admin")
    @RequireRole({"admin"})
    public Result<Map<String, Object>> adminHome() {
        Map<String, Object> data = new HashMap<>();
        data.put("pendingReview", workMapper.countPendingReview());
        data.put("totalOrders", orderMapper.countAll());
        return Result.success(data);
    }
}
