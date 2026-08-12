package com.example.decoration.controller;

import com.example.decoration.common.PageResult;
import com.example.decoration.common.RequireRole;
import com.example.decoration.common.Result;
import com.example.decoration.entity.CommissionBill;
import com.example.decoration.entity.DesignerCommissionBill;
import com.example.decoration.entity.DesignerDeposit;
import com.example.decoration.entity.TeamDeposit;
import com.example.decoration.entity.User;
import com.example.decoration.entity.Work;
import com.example.decoration.mapper.*;

import lombok.Data;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final WorkMapper workMapper;
    private final UserMapper userMapper;
    private final OrderMapper orderMapper;
    private final CommissionRuleMapper commissionRuleMapper;
    private final FeeRuleMapper feeRuleMapper;
    private final OrderFeeMapper orderFeeMapper;
    private final TeamProfileMapper teamProfileMapper;
    private final CommissionRecordMapper commissionRecordMapper;
    private final TeamDepositMapper teamDepositMapper;
    private final CommissionBillMapper commissionBillMapper;
    private final DesignerCommissionBillMapper designerCommissionBillMapper;
    private final DesignerDepositMapper designerDepositMapper;

    public AdminController(WorkMapper workMapper, UserMapper userMapper, OrderMapper orderMapper, CommissionRuleMapper commissionRuleMapper, FeeRuleMapper feeRuleMapper, OrderFeeMapper orderFeeMapper, TeamProfileMapper teamProfileMapper, CommissionRecordMapper commissionRecordMapper, TeamDepositMapper teamDepositMapper, CommissionBillMapper commissionBillMapper, DesignerCommissionBillMapper designerCommissionBillMapper, DesignerDepositMapper designerDepositMapper) {
        this.workMapper = workMapper;
        this.userMapper = userMapper;
        this.orderMapper = orderMapper;
        this.commissionRuleMapper = commissionRuleMapper;
        this.feeRuleMapper = feeRuleMapper;
        this.orderFeeMapper = orderFeeMapper;
        this.teamProfileMapper = teamProfileMapper;
        this.commissionRecordMapper = commissionRecordMapper;
        this.teamDepositMapper = teamDepositMapper;
        this.commissionBillMapper = commissionBillMapper;
        this.designerCommissionBillMapper = designerCommissionBillMapper;
        this.designerDepositMapper = designerDepositMapper;
    }

    @GetMapping("/works")
    @RequireRole({"admin"})
    public Result<PageResult<Work>> listWorks(
            @RequestParam(required = false) String reviewStatus,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        int offset = (page - 1) * pageSize;
        String status = (reviewStatus != null && !reviewStatus.isEmpty()) ? reviewStatus : "pending";
        List<Work> list = workMapper.findByCondition(null, null, null, null, status, offset, pageSize);
        long total = workMapper.countByCondition(null, null, null, null, status);
        return Result.success(PageResult.of(list, total, page, pageSize));
    }

    @PutMapping("/works/{id}/review")
    @RequireRole({"admin"})
    public Result<Void> reviewWork(@PathVariable Long id, @RequestBody ReviewRequest req) {
        workMapper.updateReviewStatus(id, req.getResult(), req.getReason());
        return Result.success();
    }

    @PutMapping("/works/{id}/takedown")
    @RequireRole({"admin"})
    public Result<Void> takedownWork(@PathVariable Long id, @RequestBody TakedownRequest req) {
        workMapper.takedown(id, req.getReason());
        return Result.success();
    }

    @GetMapping("/designers")
    @RequireRole({"admin"})
    public Result<PageResult<User>> listDesigners(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        int offset = (page - 1) * pageSize;
        List<User> list = userMapper.findDesigners(offset, pageSize);
        long total = userMapper.countDesigners();
        list.forEach(u -> u.setPasswordHash(null));
        return Result.success(PageResult.of(list, total, page, pageSize));
    }

    @GetMapping("/designers/{id}")
    @RequireRole({"admin"})
    public Result<User> getDesigner(@PathVariable Long id) {
        User user = userMapper.findById(id);
        if (user != null) user.setPasswordHash(null);
        return Result.success(user);
    }

    @PutMapping("/designers/{id}/status")
    @RequireRole({"admin"})
    public Result<Void> updateDesignerStatus(@PathVariable Long id, @RequestBody StatusRequest req) {
        userMapper.updateStatus(id, req.getStatus());
        return Result.success();
    }

    @GetMapping("/designers/{id}/orders")
    @RequireRole({"admin"})
    public Result<List<Map<String, Object>>> getDesignerOrders(@PathVariable Long id) {
        // 通过plans表关联查询设计师的接单情况
        return Result.success(List.of());
    }

    // 抽成配置
    @GetMapping("/commission/designer")
    @RequireRole({"admin"})
    public Result<List<Map<String, Object>>> getDesignerCommission() {
        return Result.success(commissionRuleMapper.findByTargetType("designer"));
    }

    @PutMapping("/commission/designer")
    @RequireRole({"admin"})
    public Result<Void> updateDesignerCommission(@RequestBody CommissionRequest req) {
        commissionRuleMapper.deleteByTargetType("designer");
        commissionRuleMapper.insert("designer", null, null, req.getRate());
        return Result.success();
    }

    @GetMapping("/commission/team")
    @RequireRole({"admin"})
    public Result<List<Map<String, Object>>> getTeamCommission() {
        return Result.success(commissionRuleMapper.findByTargetType("team"));
    }

    @PutMapping("/commission/team")
    @RequireRole({"admin"})
    public Result<Void> updateTeamCommission(@RequestBody CommissionRequest req) {
        commissionRuleMapper.deleteByTargetType("team");
        commissionRuleMapper.insert("team", null, null, req.getRate());
        return Result.success();
    }

    // 统计
    @GetMapping("/stats/orders")
    @RequireRole({"admin"})
    public Result<Map<String, Object>> statsOrders(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        long total = orderMapper.countAll();
        Map<String, Object> data = new HashMap<>();
        data.put("total", total);
        if (startDate != null && endDate != null) {
            data.put("range", orderMapper.countByDateRange(startDate, endDate));
        }
        return Result.success(data);
    }

    @GetMapping("/stats/revenue")
    @RequireRole({"admin"})
    public Result<Map<String, Object>> statsRevenue() {
        Map<String, Object> data = new HashMap<>();
        long completedOrders = orderMapper.countByStatus("completed");
        data.put("completedOrders", completedOrders);
        Map<String, Object> revenue = orderFeeMapper.sumRevenue();
        if (revenue != null) {
            data.put("totalBaseFee", revenue.get("totalBaseFee"));
            data.put("totalSupervisionFee", revenue.get("totalSupervisionFee"));
            data.put("totalFee", revenue.get("totalFee"));
        } else {
            data.put("totalBaseFee", 0);
            data.put("totalSupervisionFee", 0);
            data.put("totalFee", 0);
        }
        return Result.success(data);
    }

    @GetMapping("/stats/commission")
    @RequireRole({"admin"})
    public Result<Map<String, Object>> statsCommission() {
        Map<String, Object> data = new HashMap<>();
        data.put("designerRules", commissionRuleMapper.findByTargetType("designer"));
        data.put("teamRules", commissionRuleMapper.findByTargetType("team"));
        Map<String, Object> totals = orderFeeMapper.sumCommission();
        if (totals != null) {
            data.put("totalDesignerCommission", totals.get("totalDesignerCommission"));
            data.put("totalTeamCommission", totals.get("totalTeamCommission"));
        } else {
            data.put("totalDesignerCommission", 0);
            data.put("totalTeamCommission", 0);
        }
        return Result.success(data);
    }

    // 团队管理
    @GetMapping("/teams")
    @RequireRole({"admin"})
    public Result<PageResult<Map<String, Object>>> listTeams(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        int offset = (page - 1) * pageSize;
        List<User> users = userMapper.findByRole("team", offset, pageSize);
        long total = userMapper.countByRole("team");

        List<Map<String, Object>> list = users.stream().map(u -> {
            Map<String, Object> item = new HashMap<>();
            item.put("id", u.getId());
            item.put("nickname", u.getNickname());
            item.put("phone", u.getPhone());
            item.put("status", u.getStatus());
            var profile = teamProfileMapper.findByUserId(u.getId());
            if (profile != null) {
                item.put("companyName", profile.getCompanyName());
                item.put("city", profile.getCity());
                item.put("teamSize", profile.getTeamSize());
                item.put("description", profile.getDescription());
            }
            return item;
        }).toList();

        return Result.success(PageResult.of(list, total, page, pageSize));
    }

    @PutMapping("/teams/{id}/status")
    @RequireRole({"admin"})
    public Result<Void> updateTeamStatus(@PathVariable Long id, @RequestBody StatusRequest req) {
        userMapper.updateStatus(id, req.getStatus());
        return Result.success();
    }

    @GetMapping("/teams/{teamId}/orders")
    @RequireRole({"admin"})
    public Result<List<Map<String, Object>>> getTeamOrders(@PathVariable Long teamId) {
        List<Map<String, Object>> orders = orderMapper.findByTeamIdWithDetail(teamId);
        return Result.success(orders);
    }

    @PutMapping("/teams/{id}")
    @RequireRole({"admin"})
    public Result<Void> updateTeamInfo(@PathVariable Long id, @RequestBody TeamProfileRequest req) {
        var profile = teamProfileMapper.findByUserId(id);
        if (profile == null) {
            var newProfile = new com.example.decoration.entity.TeamProfile();
            newProfile.setUserId(id);
            newProfile.setCompanyName(req.getCompanyName());
            newProfile.setCity(req.getCity());
            newProfile.setTeamSize(req.getTeamSize());
            newProfile.setDescription(req.getDescription());
            newProfile.setPublished(true);
            teamProfileMapper.insert(newProfile);
        } else {
            profile.setCompanyName(req.getCompanyName());
            profile.setCity(req.getCity());
            profile.setTeamSize(req.getTeamSize());
            profile.setDescription(req.getDescription());
            teamProfileMapper.update(profile);
        }
        return Result.success();
    }

    // 佣金结算
    @GetMapping("/commissions")
    @RequireRole({"admin"})
    public Result<PageResult<Map<String, Object>>> listCommissions(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String status) {
        int offset = (page - 1) * pageSize;
        List<Map<String, Object>> list = commissionRecordMapper.findByStatus(status, offset, pageSize);
        long total = commissionRecordMapper.countByStatus(status);
        return Result.success(PageResult.of(list, total, page, pageSize));
    }

    @PostMapping("/commissions/{id}/confirm")
    @RequireRole({"admin"})
    public Result<Void> confirmCommission(@PathVariable Long id) {
        Map<String, Object> record = commissionRecordMapper.findById(id);
        if (record == null) {
            return Result.error(404, "佣金记录不存在");
        }
        if (!"pending".equals(record.get("status"))) {
            return Result.error(400, "该记录已确认");
        }
        commissionRecordMapper.confirm(id);
        return Result.success();
    }

    // 保证金管理
    @GetMapping("/deposits")
    @RequireRole({"admin"})
    public Result<PageResult<TeamDeposit>> listDeposits(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        int offset = (page - 1) * pageSize;
        List<TeamDeposit> list = teamDepositMapper.findAll(offset, pageSize);
        long total = teamDepositMapper.countAll();
        return Result.success(PageResult.of(list, total, page, pageSize));
    }

    @PostMapping("/deposits/{teamId}/adjust")
    @RequireRole({"admin"})
    public Result<Void> adjustDeposit(@PathVariable Long teamId, @RequestBody DepositAdjustRequest req) {
        TeamDeposit deposit = teamDepositMapper.findByTeamId(teamId);
        if (deposit == null) {
            deposit = new TeamDeposit();
            deposit.setTeamId(teamId);
            deposit.setAmount(req.getAmount());
            deposit.setStatus("active");
            teamDepositMapper.insert(deposit);
        } else {
            double newAmount = deposit.getAmount() + req.getAmount();
            teamDepositMapper.updateAmount(teamId, newAmount);
        }
        teamDepositMapper.insertLog(teamId, req.getType(), req.getAmount(), req.getRemark());
        return Result.success();
    }

    @GetMapping("/deposits/{teamId}/logs")
    @RequireRole({"admin"})
    public Result<PageResult<Map<String, Object>>> getDepositLogs(@PathVariable Long teamId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        int offset = (page - 1) * pageSize;
        List<Map<String, Object>> list = teamDepositMapper.findLogsByTeamId(teamId, offset, pageSize);
        long total = teamDepositMapper.countLogsByTeamId(teamId);
        return Result.success(PageResult.of(list, total, page, pageSize));
    }

    // 提成账单管理
    @GetMapping("/bills")
    @RequireRole({"admin"})
    public Result<PageResult<CommissionBill>> listBills(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String status) {
        int offset = (page - 1) * pageSize;
        List<CommissionBill> list;
        long total;
        if (status != null && !status.isEmpty()) {
            list = commissionBillMapper.findByStatus(status, offset, pageSize);
            total = commissionBillMapper.countByStatus(status);
        } else {
            list = commissionBillMapper.findAll(offset, pageSize);
            total = commissionBillMapper.countAll();
        }
        return Result.success(PageResult.of(list, total, page, pageSize));
    }

    @PostMapping("/bills/{id}/settle")
    @RequireRole({"admin"})
    public Result<Void> settleBill(@PathVariable Long id) {
        CommissionBill bill = commissionBillMapper.findById(id);
        if (bill == null) {
            return Result.error(404, "账单不存在");
        }
        if ("settled".equals(bill.getStatus())) {
            return Result.error(400, "账单已结算");
        }
        TeamDeposit deposit = teamDepositMapper.findByTeamId(bill.getTeamId());
        if (deposit != null && deposit.getAmount() >= bill.getTotal()) {
            double newAmount = deposit.getAmount() - bill.getTotal();
            teamDepositMapper.updateAmount(bill.getTeamId(), newAmount);
            teamDepositMapper.insertLog(bill.getTeamId(), "deduct", -bill.getTotal(), "结算提成账单: " + bill.getMonth());
        }
        commissionBillMapper.settle(id);
        return Result.success();
    }

    // 设计师提成账单管理
    @GetMapping("/designer-bills")
    @RequireRole({"admin"})
    public Result<PageResult<DesignerCommissionBill>> listDesignerBills(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String status) {
        int offset = (page - 1) * pageSize;
        List<DesignerCommissionBill> list;
        long total;
        if (status != null && !status.isEmpty()) {
            list = designerCommissionBillMapper.findByStatus(status, offset, pageSize);
            total = designerCommissionBillMapper.countByStatus(status);
        } else {
            list = designerCommissionBillMapper.findAll(offset, pageSize);
            total = designerCommissionBillMapper.countAll();
        }
        return Result.success(PageResult.of(list, total, page, pageSize));
    }

    @PostMapping("/designer-bills/{id}/settle")
    @RequireRole({"admin"})
    public Result<Void> settleDesignerBill(@PathVariable Long id) {
        DesignerCommissionBill bill = designerCommissionBillMapper.findById(id);
        if (bill == null) {
            return Result.error(404, "账单不存在");
        }
        if ("settled".equals(bill.getStatus())) {
            return Result.error(400, "账单已结算");
        }
        DesignerDeposit deposit = designerDepositMapper.findByDesignerId(bill.getDesignerId());
        if (deposit != null && deposit.getAmount() >= bill.getTotal()) {
            double newAmount = deposit.getAmount() - bill.getTotal();
            designerDepositMapper.updateAmount(bill.getDesignerId(), newAmount);
            designerDepositMapper.insertLog(bill.getDesignerId(), "deduct", -bill.getTotal(), "结算提成账单: " + bill.getMonth());
        }
        designerCommissionBillMapper.settle(id);
        return Result.success();
    }

    // 设计师保证金管理
    @GetMapping("/designer-deposits")
    @RequireRole({"admin"})
    public Result<PageResult<DesignerDeposit>> listDesignerDeposits(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        int offset = (page - 1) * pageSize;
        List<DesignerDeposit> list = designerDepositMapper.findAll(offset, pageSize);
        long total = designerDepositMapper.countAll();
        return Result.success(PageResult.of(list, total, page, pageSize));
    }

    @PostMapping("/designer-deposits/{designerId}/adjust")
    @RequireRole({"admin"})
    public Result<Void> adjustDesignerDeposit(@PathVariable Long designerId, @RequestBody DepositAdjustRequest req) {
        DesignerDeposit deposit = designerDepositMapper.findByDesignerId(designerId);
        if (deposit == null) {
            deposit = new DesignerDeposit();
            deposit.setDesignerId(designerId);
            deposit.setAmount(req.getAmount());
            deposit.setStatus("active");
            designerDepositMapper.insert(deposit);
        } else {
            double newAmount = deposit.getAmount() + req.getAmount();
            designerDepositMapper.updateAmount(designerId, newAmount);
        }
        designerDepositMapper.insertLog(designerId, req.getType(), req.getAmount(), req.getRemark());
        return Result.success();
    }

    @Data
    public static class ReviewRequest {
        private String result;
        private String reason;
    }

    @Data
    public static class TakedownRequest {
        private String reason;
    }

    @Data
    public static class StatusRequest {
        private String status;
    }

    @Data
    public static class CommissionRequest {
        private double rate;
    }

    @Data
    public static class TeamProfileRequest {
        private String companyName;
        private String city;
        private Integer teamSize;
        private String description;
    }

    @Data
    public static class DepositAdjustRequest {
        private Double amount;
        private String type;
        private String remark;
    }
}
