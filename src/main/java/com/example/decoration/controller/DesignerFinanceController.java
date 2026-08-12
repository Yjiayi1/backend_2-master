package com.example.decoration.controller;

import com.example.decoration.common.*;
import com.example.decoration.entity.DesignerCommissionBill;
import com.example.decoration.entity.DesignerDeposit;
import com.example.decoration.entity.Payment;
import com.example.decoration.mapper.DesignerCommissionBillMapper;
import com.example.decoration.mapper.DesignerDepositMapper;
import com.example.decoration.mapper.PaymentMapper;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/designer")
public class DesignerFinanceController {

    private final DesignerDepositMapper designerDepositMapper;
    private final DesignerCommissionBillMapper designerCommissionBillMapper;
    private final PaymentMapper paymentMapper;

    public DesignerFinanceController(DesignerDepositMapper designerDepositMapper,
                                     DesignerCommissionBillMapper designerCommissionBillMapper,
                                     PaymentMapper paymentMapper) {
        this.designerDepositMapper = designerDepositMapper;
        this.designerCommissionBillMapper = designerCommissionBillMapper;
        this.paymentMapper = paymentMapper;
    }

    @GetMapping("/deposit")
    @RequireRole({"designer"})
    public Result<DesignerDeposit> getMyDeposit() {
        Long designerId = UserContext.getUserId();
        DesignerDeposit deposit = designerDepositMapper.findByDesignerId(designerId);
        return Result.success(deposit);
    }

    @GetMapping("/deposit/logs")
    @RequireRole({"designer"})
    public Result<PageResult<Map<String, Object>>> getMyDepositLogs(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        Long designerId = UserContext.getUserId();
        int offset = (page - 1) * pageSize;
        List<Map<String, Object>> list = designerDepositMapper.findLogsByDesignerId(designerId, offset, pageSize);
        long total = designerDepositMapper.countLogsByDesignerId(designerId);
        return Result.success(PageResult.of(list, total, page, pageSize));
    }

    @GetMapping("/bills")
    @RequireRole({"designer"})
    public Result<PageResult<DesignerCommissionBill>> getMyBills(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        Long designerId = UserContext.getUserId();
        int offset = (page - 1) * pageSize;
        List<DesignerCommissionBill> list = designerCommissionBillMapper.findByDesignerId(designerId, offset, pageSize);
        long total = designerCommissionBillMapper.countByDesignerId(designerId);
        return Result.success(PageResult.of(list, total, page, pageSize));
    }

    @GetMapping("/payments")
    @RequireRole({"designer"})
    public Result<List<Payment>> getMyPayments() {
        Long designerId = UserContext.getUserId();
        List<Payment> payments = paymentMapper.findByReceiverAndStatus(designerId, "confirmed");
        return Result.success(payments);
    }
}
