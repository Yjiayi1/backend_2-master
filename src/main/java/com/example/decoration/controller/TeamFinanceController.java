package com.example.decoration.controller;

import com.example.decoration.common.*;
import com.example.decoration.entity.CommissionBill;
import com.example.decoration.entity.TeamDeposit;
import com.example.decoration.mapper.CommissionBillMapper;
import com.example.decoration.mapper.TeamDepositMapper;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/team")
public class TeamFinanceController {

    private final TeamDepositMapper teamDepositMapper;
    private final CommissionBillMapper commissionBillMapper;

    public TeamFinanceController(TeamDepositMapper teamDepositMapper, CommissionBillMapper commissionBillMapper) {
        this.teamDepositMapper = teamDepositMapper;
        this.commissionBillMapper = commissionBillMapper;
    }

    @GetMapping("/deposit")
    @RequireRole({"team"})
    public Result<TeamDeposit> getMyDeposit() {
        Long teamId = UserContext.getUserId();
        TeamDeposit deposit = teamDepositMapper.findByTeamId(teamId);
        return Result.success(deposit);
    }

    @GetMapping("/deposit/logs")
    @RequireRole({"team"})
    public Result<PageResult<Map<String, Object>>> getMyDepositLogs(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        Long teamId = UserContext.getUserId();
        int offset = (page - 1) * pageSize;
        List<Map<String, Object>> list = teamDepositMapper.findLogsByTeamId(teamId, offset, pageSize);
        long total = teamDepositMapper.countLogsByTeamId(teamId);
        return Result.success(PageResult.of(list, total, page, pageSize));
    }

    @GetMapping("/bills")
    @RequireRole({"team"})
    public Result<PageResult<CommissionBill>> getMyBills(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        Long teamId = UserContext.getUserId();
        int offset = (page - 1) * pageSize;
        List<CommissionBill> list = commissionBillMapper.findByTeamId(teamId, offset, pageSize);
        long total = commissionBillMapper.countByTeamId(teamId);
        return Result.success(PageResult.of(list, total, page, pageSize));
    }
}
