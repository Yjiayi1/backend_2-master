package com.example.decoration.controller;

import com.example.decoration.common.PageResult;
import com.example.decoration.common.RequireRole;
import com.example.decoration.common.Result;
import com.example.decoration.common.UserContext;
import com.example.decoration.entity.Cooperation;
import com.example.decoration.entity.Order;
import com.example.decoration.mapper.CooperationMapper;
import com.example.decoration.mapper.OrderMapper;

import lombok.Data;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cooperations")
public class CooperationController {

    private final CooperationMapper cooperationMapper;
    private final OrderMapper orderMapper;

    public CooperationController(CooperationMapper cooperationMapper, OrderMapper orderMapper) {
        this.cooperationMapper = cooperationMapper;
        this.orderMapper = orderMapper;
    }

    @PostMapping
    @RequireRole({"client", "designer", "team"})
    public Result<Map<String, Long>> create(@RequestBody CreateRequest req) {
        Long userId = UserContext.getUserId();
        String role = UserContext.getRole();

        int existing = cooperationMapper.countPending(userId, req.getTargetId(), req.getRequirementId());
        if (existing > 0) {
            return Result.error(400, "已存在待处理的合作请求");
        }

        Cooperation cooperation = new Cooperation();
        cooperation.setInitiatorId(userId);
        cooperation.setInitiatorRole(role);
        cooperation.setTargetId(req.getTargetId());
        cooperation.setTargetType(req.getTargetType());
        // 直接按角色定向：客户方与乙方（团队/设计师）
        if ("client".equals(role)) {
            cooperation.setClientId(userId);
            cooperation.setTeamId(req.getTargetId());
        } else {
            cooperation.setClientId(req.getTargetId());
            cooperation.setTeamId(userId);
        }
        cooperation.setRequirementId(req.getRequirementId());
        cooperation.setMessage(req.getMessage());
        cooperation.setStatus("pending");
        cooperationMapper.insert(cooperation);

        return Result.success(Map.of("id", cooperation.getId()));
    }

    @GetMapping
    @RequireRole({"client", "designer", "team"})
    public Result<PageResult<Cooperation>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String status) {
        Long userId = UserContext.getUserId();
        int offset = (page - 1) * pageSize;
        List<Cooperation> list = cooperationMapper.findByUser(userId, status, offset, pageSize);
        long total = cooperationMapper.countByUser(userId, status);
        return Result.success(PageResult.of(list, total, page, pageSize));
    }

    @PostMapping("/{id}/accept")
    @RequireRole({"client", "designer", "team"})
    @Transactional
    public Result<Map<String, Object>> accept(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        Cooperation cooperation = cooperationMapper.findById(id);
        if (cooperation == null) {
            return Result.error(404, "合作请求不存在");
        }
        if (!cooperation.getTargetId().equals(userId)) {
            return Result.error(403, "只有接收方可以同意合作");
        }

        // 幂等：合作已被接受时，直接返回原订单，不再建单
        if ("accepted".equals(cooperation.getStatus())) {
            Order existing = orderMapper.findByCooperationId(id);
            return Result.success(buildAcceptResponse(cooperation, existing));
        }
        if (!"pending".equals(cooperation.getStatus())) {
            return Result.error(400, "该请求已处理");
        }

        cooperationMapper.updateStatus(id, "accepted");

        Order order = null;
        // 只有“客户 ↔ 团队”方向的合作会产生订单
        if (isClientTeamCooperation(cooperation)) {
            Long clientId = resolveClientId(cooperation);
            Long teamId = resolveTeamId(cooperation);

            // 双重保险：即便前置校验漏了幂等（并发），也用 cooperation_id 唯一索引兜底
            Order dup = orderMapper.findByCooperationId(id);
            if (dup != null) {
                order = dup;
            } else {
                order = new Order();
                order.setCooperationId(id);
                order.setClientId(clientId);
                order.setTeamId(teamId);
                order.setPlanId(null);
                order.setRequirementId(cooperation.getRequirementId());
                order.setStatus("pending_team");
                orderMapper.insert(order);
            }
        }

        return Result.success(buildAcceptResponse(cooperation, order));
    }

    private boolean isClientTeamCooperation(Cooperation c) {
        // 优先看已回填的 client_id / team_id；两者齐备即视为客户-团队
        if (c.getClientId() != null && c.getTeamId() != null) return true;
        // 兼容旧数据：targetType=team 或双方角色包含 client + team
        return "team".equals(c.getTargetType());
    }

    private Long resolveClientId(Cooperation c) {
        if (c.getClientId() != null) return c.getClientId();
        return "client".equals(c.getInitiatorRole()) ? c.getInitiatorId() : c.getTargetId();
    }

    private Long resolveTeamId(Cooperation c) {
        if (c.getTeamId() != null) return c.getTeamId();
        return "client".equals(c.getInitiatorRole()) ? c.getTargetId() : c.getInitiatorId();
    }

    private Map<String, Object> buildAcceptResponse(Cooperation c, Order order) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("cooperationId", c.getId());
        data.put("status", "accepted");
        data.put("orderId", order != null ? order.getId() : null);
        return data;
    }

    @PostMapping("/{id}/reject")
    @RequireRole({"client", "designer", "team"})
    public Result<Void> reject(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        Cooperation cooperation = cooperationMapper.findById(id);
        if (cooperation == null) {
            return Result.error(404, "合作请求不存在");
        }
        if (!cooperation.getTargetId().equals(userId)) {
            return Result.error(403, "只有接收方可以拒绝合作");
        }
        if (!"pending".equals(cooperation.getStatus())) {
            return Result.error(400, "该请求已处理");
        }
        cooperationMapper.updateStatus(id, "rejected");
        return Result.success();
    }

    @PostMapping("/{id}/cancel")
    @RequireRole({"client", "designer", "team"})
    public Result<Void> cancel(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        Cooperation cooperation = cooperationMapper.findById(id);
        if (cooperation == null) {
            return Result.error(404, "合作请求不存在");
        }
        if (!cooperation.getInitiatorId().equals(userId)) {
            return Result.error(403, "只有发起方可以取消合作");
        }
        if (!"pending".equals(cooperation.getStatus())) {
            return Result.error(400, "该请求已处理");
        }
        cooperationMapper.updateStatus(id, "cancelled");
        return Result.success();
    }

    @GetMapping("/check")
    @RequireRole({"client", "designer", "team"})
    public Result<Map<String, Object>> check(
            @RequestParam String targetType,
            @RequestParam(required = false) Long targetId,
            @RequestParam(required = false) Long requirementId) {
        Long userId = UserContext.getUserId();
        Cooperation cooperation = cooperationMapper.findLatestBetween(userId, targetId, requirementId);

        Map<String, Object> data = new HashMap<>();
        if (cooperation != null) {
            data.put("exists", true);
            data.put("status", cooperation.getStatus());
        } else {
            data.put("exists", false);
            data.put("status", null);
        }
        return Result.success(data);
    }

    @Data
    public static class CreateRequest {
        private String targetType;
        private Long targetId;
        private Long requirementId;
        private String message;
    }
}