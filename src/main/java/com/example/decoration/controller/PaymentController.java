package com.example.decoration.controller;

import com.example.decoration.common.*;
import com.example.decoration.entity.*;
import com.example.decoration.mapper.*;

import lombok.Data;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentMapper paymentMapper;
    private final PaymentPlanMapper paymentPlanMapper;
    private final OrderMapper orderMapper;
    private final CommissionRuleMapper commissionRuleMapper;
    private final CommissionRecordMapper commissionRecordMapper;
    private final CommissionBillMapper commissionBillMapper;
    private final DesignerCommissionBillMapper designerCommissionBillMapper;
    private final UserMapper userMapper;
    private final PlanMapper planMapper;
    private final ConstructionNodeMapper constructionNodeMapper;

    public PaymentController(PaymentMapper paymentMapper, PaymentPlanMapper paymentPlanMapper,
                             OrderMapper orderMapper, CommissionRuleMapper commissionRuleMapper,
                             CommissionRecordMapper commissionRecordMapper, CommissionBillMapper commissionBillMapper,
                             DesignerCommissionBillMapper designerCommissionBillMapper,
                             UserMapper userMapper, PlanMapper planMapper,
                             ConstructionNodeMapper constructionNodeMapper) {
        this.paymentMapper = paymentMapper;
        this.paymentPlanMapper = paymentPlanMapper;
        this.orderMapper = orderMapper;
        this.commissionRuleMapper = commissionRuleMapper;
        this.commissionRecordMapper = commissionRecordMapper;
        this.commissionBillMapper = commissionBillMapper;
        this.designerCommissionBillMapper = designerCommissionBillMapper;
        this.userMapper = userMapper;
        this.planMapper = planMapper;
        this.constructionNodeMapper = constructionNodeMapper;
    }

    @GetMapping("/order/{orderId}")
    @RequireRole({"client", "team"})
    public Result<List<PaymentPlan>> getPaymentPlans(@PathVariable Long orderId) {
        List<PaymentPlan> plans = paymentPlanMapper.findByOrderId(orderId);
        for (PaymentPlan plan : plans) {
            if (plan.getNodeId() != null) {
                ConstructionNode node = constructionNodeMapper.findById(plan.getNodeId());
                if (node != null) {
                    plan.setNodeName(node.getName());
                }
            }
        }
        return Result.success(plans);
    }

    @GetMapping("/order/{orderId}/records")
    @RequireRole({"client", "team"})
    public Result<List<Payment>> getPaymentRecords(@PathVariable Long orderId) {
        List<Payment> payments = paymentMapper.findByOrderId(orderId);
        return Result.success(payments);
    }

    @PostMapping("/plan/{planId}/confirm-payment")
    @RequireRole({"client"})
    public Result<Void> confirmPayment(@PathVariable Long planId) {
        PaymentPlan paymentPlan = paymentPlanMapper.findById(planId);
        if (paymentPlan == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "付款计划不存在");
        }
        if ("paid".equals(paymentPlan.getStatus())) {
            throw new BusinessException(400, "已确认付款");
        }
        Order order = orderMapper.findById(paymentPlan.getOrderId());
        if (order == null || !order.getClientId().equals(UserContext.getUserId())) {
            throw new BusinessException(403, "无权操作");
        }
        paymentPlanMapper.updateStatus(planId, "paid");

        Payment payment = paymentMapper.findByPaymentPlanId(planId);
        if (payment != null) {
            paymentMapper.confirm(payment.getId());
            generateCommissionForPayment(payment, order);
        } else {
            Payment newPayment = new Payment();
            newPayment.setPaymentPlanId(planId);
            newPayment.setOrderId(order.getId());
            newPayment.setPayerId(order.getClientId());
            newPayment.setReceiverId(order.getTeamId());
            newPayment.setAmount(paymentPlan.getAmount());
            newPayment.setStatus("confirmed");
            newPayment.setType("construction");
            paymentMapper.insert(newPayment);
            generateCommissionForPayment(newPayment, order);
        }
        return Result.success();
    }

    @GetMapping("/pending")
    @RequireRole({"client"})
    public Result<List<Payment>> getPendingPayments() {
        Long clientId = UserContext.getUserId();
        List<Payment> payments = paymentMapper.findByPayerAndStatus(clientId, "pending");
        return Result.success(payments);
    }

    private void generateCommissionForPayment(Payment payment, Order order) {
        Map<String, Object> teamRule = commissionRuleMapper.findFirstByTargetType("team");
        if (teamRule == null || teamRule.get("rate") == null) return;

        double rate = ((Number) teamRule.get("rate")).doubleValue();
        double commission = payment.getAmount() * rate;

        User teamUser = userMapper.findById(order.getTeamId());
        String teamName = teamUser != null ? teamUser.getNickname() : "";
        commissionRecordMapper.insert(order.getId(), order.getTeamId(), "team", teamName,
                payment.getAmount(), rate, commission, "pending");

        String month = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        CommissionBill bill = new CommissionBill();
        bill.setTeamId(order.getTeamId());
        bill.setMonth(month);
        bill.setTotal(commission);
        bill.setStatus("pending");
        commissionBillMapper.insertOrAccumulate(bill);
    }

    @GetMapping("/design/plan/{planId}")
    @RequireRole({"client", "designer"})
    public Result<Payment> getDesignPayment(@PathVariable Long planId) {
        Payment payment = paymentMapper.findByPlanId(planId);
        return Result.success(payment);
    }

    @PostMapping("/design/{paymentId}/confirm")
    @RequireRole({"client"})
    public Result<Void> confirmDesignPayment(@PathVariable Long paymentId) {
        Payment payment = paymentMapper.findById(paymentId);
        if (payment == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "付款记录不存在");
        }
        if (!"design".equals(payment.getType())) {
            throw new BusinessException(400, "非设计费付款记录");
        }
        if (!payment.getPayerId().equals(UserContext.getUserId())) {
            throw new BusinessException(403, "无权操作");
        }
        if ("confirmed".equals(payment.getStatus())) {
            throw new BusinessException(400, "已确认付款");
        }
        paymentMapper.confirm(payment.getId());
        generateCommissionForDesignPayment(payment);
        return Result.success();
    }

    private void generateCommissionForDesignPayment(Payment payment) {
        Map<String, Object> designerRule = commissionRuleMapper.findFirstByTargetType("designer");
        if (designerRule == null || designerRule.get("rate") == null) return;

        double rate = ((Number) designerRule.get("rate")).doubleValue();
        double commission = payment.getAmount() * rate;

        User designer = userMapper.findById(payment.getReceiverId());
        String designerName = designer != null ? designer.getNickname() : "";
        commissionRecordMapper.insert(null, payment.getReceiverId(), "designer", designerName,
                payment.getAmount(), rate, commission, "pending");

        String month = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        DesignerCommissionBill bill = new DesignerCommissionBill();
        bill.setDesignerId(payment.getReceiverId());
        bill.setMonth(month);
        bill.setTotal(commission);
        bill.setStatus("pending");
        designerCommissionBillMapper.insertOrAccumulate(bill);
    }
}
