package com.example.decoration.controller;

import com.example.decoration.common.*;
import com.example.decoration.entity.ConstructionNode;
import com.example.decoration.entity.Issue;
import com.example.decoration.entity.Order;
import com.example.decoration.entity.OrderFee;
import com.example.decoration.entity.OrderMessage;
import com.example.decoration.entity.Payment;
import com.example.decoration.entity.PaymentPlan;
import com.example.decoration.entity.Plan;
import com.example.decoration.entity.User;
import com.example.decoration.mapper.*;

import lombok.Data;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderMapper orderMapper;
    private final ConstructionPlanMapper constructionPlanMapper;
    private final ConstructionMilestoneMapper constructionMilestoneMapper;
    private final ConstructionNodeMapper constructionNodeMapper;
    private final NodePhotoMapper nodePhotoMapper;
    private final IssueMapper issueMapper;
    private final IssueImageMapper issueImageMapper;
    private final OrderFeeMapper orderFeeMapper;
    private final CommissionRuleMapper commissionRuleMapper;
    private final FeeRuleMapper feeRuleMapper;
    private final CommissionRecordMapper commissionRecordMapper;
    private final UserMapper userMapper;
    private final PlanMapper planMapper;
    private final OrderMessageMapper orderMessageMapper;
    private final PaymentPlanMapper paymentPlanMapper;
    private final PaymentMapper paymentMapper;

    public OrderController(OrderMapper orderMapper, ConstructionPlanMapper constructionPlanMapper, ConstructionMilestoneMapper constructionMilestoneMapper, ConstructionNodeMapper constructionNodeMapper, NodePhotoMapper nodePhotoMapper, IssueMapper issueMapper, IssueImageMapper issueImageMapper, OrderFeeMapper orderFeeMapper, CommissionRuleMapper commissionRuleMapper, FeeRuleMapper feeRuleMapper, CommissionRecordMapper commissionRecordMapper, UserMapper userMapper, PlanMapper planMapper, OrderMessageMapper orderMessageMapper, PaymentPlanMapper paymentPlanMapper, PaymentMapper paymentMapper) {
        this.orderMapper = orderMapper;
        this.constructionPlanMapper = constructionPlanMapper;
        this.constructionMilestoneMapper = constructionMilestoneMapper;
        this.constructionNodeMapper = constructionNodeMapper;
        this.nodePhotoMapper = nodePhotoMapper;
        this.issueMapper = issueMapper;
        this.issueImageMapper = issueImageMapper;
        this.orderFeeMapper = orderFeeMapper;
        this.commissionRuleMapper = commissionRuleMapper;
        this.feeRuleMapper = feeRuleMapper;
        this.commissionRecordMapper = commissionRecordMapper;
        this.userMapper = userMapper;
        this.planMapper = planMapper;
        this.orderMessageMapper = orderMessageMapper;
        this.paymentPlanMapper = paymentPlanMapper;
        this.paymentMapper = paymentMapper;
    }

    // 订单创建统一由 POST /cooperations/{id}/accept 事务内完成；
    // 客户端不再直接建单，避免绕过合作流程和写入未经服务器校验的 teamId。

    @GetMapping
    @RequireRole({"client", "team", "admin"})
    public Result<PageResult<Order>> listOrders(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String status) {
        int offset = (page - 1) * pageSize;
        String role = UserContext.getRole();
        Long userId = UserContext.getUserId();
        List<Order> list;
        long total;

        if ("client".equals(role)) {
            if (status != null && !status.isEmpty()) {
                list = orderMapper.findByClientIdAndStatus(userId, status, offset, pageSize);
                total = orderMapper.countByClientIdAndStatus(userId, status);
            } else {
                list = orderMapper.findByClientId(userId, offset, pageSize);
                total = orderMapper.countByClientId(userId);
            }
        } else if ("team".equals(role)) {
            if (status != null && !status.isEmpty()) {
                list = orderMapper.findByTeamIdAndStatus(userId, status, offset, pageSize);
                total = orderMapper.countByTeamIdAndStatus(userId, status);
            } else {
                list = orderMapper.findByTeamId(userId, offset, pageSize);
                total = orderMapper.countByTeamId(userId);
            }
        } else {
            if (status != null && !status.isEmpty()) {
                list = orderMapper.findByStatus(status, offset, pageSize);
                total = orderMapper.countByStatus(status);
            } else {
                list = orderMapper.findAll(offset, pageSize);
                total = orderMapper.countAll();
            }
        }
        return Result.success(PageResult.of(list, total, page, pageSize));
    }

    @GetMapping("/{id}/construction-plan")
    @RequireRole({"client", "team"})
    public Result<Map<String, Object>> getConstructionPlan(@PathVariable Long id) {
        Map<String, Object> plan = constructionPlanMapper.findByOrderId(id);
        if (plan == null) {
            return Result.success(null);
        }
        Object planIdObj = plan.get("id");
        if (planIdObj == null) {
            planIdObj = plan.get("ID");
        }
        if (planIdObj instanceof Number) {
            Long planId = ((Number) planIdObj).longValue();
            List<Map<String, Object>> milestones = constructionMilestoneMapper.findByPlanId(planId);
            plan.put("milestones", milestones);
        }
        return Result.success(plan);
    }

    @PostMapping("/{id}/construction-plan")
    @RequireRole({"team"})
    public Result<Void> submitConstructionPlan(@PathVariable Long id, @RequestBody ConstructionPlanRequest req) {
        Map<String, Object> existing = constructionPlanMapper.findByOrderId(id);
        if (existing != null) {
            throw new BusinessException(400, "施工计划已提交，无法重复提交");
        }
        constructionPlanMapper.insert(id, req.getStartDate(), req.getEndDate(), req.getAmount());
        Map<String, Object> plan = constructionPlanMapper.findByOrderId(id);
        if (plan != null) {
            Object planIdObj = plan.get("id");
            if (planIdObj == null) planIdObj = plan.get("ID");
            if (planIdObj instanceof Number) {
                Long planId = ((Number) planIdObj).longValue();
                if (req.getMilestones() != null) {
                    for (MilestoneItem m : req.getMilestones()) {
                        constructionMilestoneMapper.insert(planId, m.getName(), m.getPlannedDate());
                    }
                }
            }
        }
        return Result.success();
    }

    @PostMapping("/{id}/construction-plan/confirm")
    @RequireRole({"client"})
    public Result<Void> confirmConstructionPlan(@PathVariable Long id) {
        constructionPlanMapper.confirm(id);
        orderMapper.updateStatus(id, "in_progress");
        generatePaymentPlans(id);
        return Result.success();
    }

    private void generatePaymentPlans(Long orderId) {
        Map<String, Object> cp = constructionPlanMapper.findByOrderId(orderId);
        if (cp == null || cp.get("amount") == null) return;
        double totalAmount = ((Number) cp.get("amount")).doubleValue();

        List<ConstructionNode> nodes = constructionNodeMapper.findByOrderId(orderId);
        for (ConstructionNode node : nodes) {
            if (node.getPaymentPercent() != null && node.getPaymentPercent() > 0) {
                PaymentPlan existing = paymentPlanMapper.findByNodeId(node.getId());
                if (existing != null) continue;
                double amount = totalAmount * node.getPaymentPercent() / 100.0;
                PaymentPlan plan = new PaymentPlan();
                plan.setOrderId(orderId);
                plan.setNodeId(node.getId());
                plan.setPhase("node");
                plan.setAmount(amount);
                plan.setStatus("pending");
                paymentPlanMapper.insert(plan);
            }
        }
    }

    private void syncPaymentPlanForNode(Long orderId, ConstructionNode node) {
        Map<String, Object> cp = constructionPlanMapper.findByOrderId(orderId);
        if (cp == null || cp.get("amount") == null) return;
        double totalAmount = ((Number) cp.get("amount")).doubleValue();

        PaymentPlan existing = paymentPlanMapper.findByNodeId(node.getId());
        if (node.getPaymentPercent() != null && node.getPaymentPercent() > 0) {
            double amount = totalAmount * node.getPaymentPercent() / 100.0;
            if (existing != null) {
                if ("pending".equals(existing.getStatus())) {
                    paymentPlanMapper.updateAmountByNodeId(node.getId(), amount);
                }
            } else {
                PaymentPlan plan = new PaymentPlan();
                plan.setOrderId(orderId);
                plan.setNodeId(node.getId());
                plan.setPhase("node");
                plan.setAmount(amount);
                plan.setStatus("pending");
                paymentPlanMapper.insert(plan);
            }
        } else {
            if (existing != null && "pending".equals(existing.getStatus())) {
                paymentPlanMapper.deleteByNodeIdIfPending(node.getId());
            }
        }
    }

    @GetMapping("/{id}/supervision-records")
    @RequireRole({"client", "team"})
    public Result<List<ConstructionNode>> getSupervisionRecords(@PathVariable Long id) {
        List<ConstructionNode> nodes = constructionNodeMapper.findByOrderId(id);
        return Result.success(nodes);
    }

    @GetMapping("/{id}/progress")
    @RequireRole({"client", "team"})
    public Result<Map<String, Object>> getProgress(@PathVariable Long id) {
        List<ConstructionNode> nodes = constructionNodeMapper.findByOrderId(id);
        long total = constructionNodeMapper.countByOrderId(id);
        long done = constructionNodeMapper.countDoneByOrderId(id);
        int percentage = total == 0 ? 0 : (int) (done * 100 / total);

        Map<String, Object> data = new HashMap<>();
        data.put("percentage", percentage);
        data.put("nodes", nodes);
        return Result.success(data);
    }

    @PutMapping("/{id}/nodes/{nodeId}/confirm")
    @RequireRole({"client"})
    public Result<Void> confirmNode(@PathVariable Long id, @PathVariable Long nodeId, @RequestBody ConfirmNodeRequest req) {
        ConstructionNode node = constructionNodeMapper.findById(nodeId);
        if (node == null || !node.getOrderId().equals(id)) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "节点不存在");
        }
        if ("pass".equals(req.getResult())) {
            constructionNodeMapper.updateAcceptance(nodeId, "pass", req.getComment());
            constructionNodeMapper.confirmByClient(nodeId);
            triggerPaymentForNode(id, nodeId);
            tryAutoCompleteOrder(id);
        } else if ("reject".equals(req.getResult())) {
            constructionNodeMapper.updateAcceptance(nodeId, "reject", req.getComment());
        } else {
            throw new BusinessException(400, "result 必须为 pass 或 reject");
        }
        return Result.success();
    }

    private void triggerPaymentForNode(Long orderId, Long nodeId) {
        PaymentPlan plan = paymentPlanMapper.findByNodeId(nodeId);
        if (plan == null || !"pending".equals(plan.getStatus())) return;

        Order order = orderMapper.findById(orderId);
        if (order == null) return;

        paymentPlanMapper.updateStatus(plan.getId(), "awaiting_payment");

        Payment payment = new Payment();
        payment.setPaymentPlanId(plan.getId());
        payment.setOrderId(orderId);
        payment.setPayerId(order.getClientId());
        payment.setReceiverId(order.getTeamId());
        payment.setAmount(plan.getAmount());
        payment.setStatus("pending");
        paymentMapper.insert(payment);
    }

    @PostMapping("/{id}/nodes")
    @RequireRole({"client", "team"})
    public Result<Map<String, Long>> addNode(@PathVariable Long id, @RequestBody NodeRequest req) {
        long existing = constructionNodeMapper.countByOrderId(id);
        if (existing >= 10) {
            throw new BusinessException(400, "施工节点最多10个");
        }
        ConstructionNode node = new ConstructionNode();
        node.setOrderId(id);
        node.setName(req.getName());
        node.setPlanDate(req.getPlanDate());
        node.setActualDate(req.getActualDate());
        node.setStatus(req.getStatus() != null ? req.getStatus() : "pending");
        node.setPaymentPercent(req.getPaymentPercent());
        constructionNodeMapper.insert(node);
        syncPaymentPlanForNode(id, node);
        return Result.success(Map.of("id", node.getId()));
    }

    @PostMapping("/{id}/nodes/{nodeId}/photos")
    @RequireRole({"team"})
    public Result<Void> addNodePhotos(@PathVariable Long id, @PathVariable Long nodeId, @RequestBody PhotosRequest req) {
        List<ConstructionNode> nodes = constructionNodeMapper.findByOrderId(id);
        int targetIndex = -1;
        for (int i = 0; i < nodes.size(); i++) {
            if (nodes.get(i).getId().equals(nodeId)) {
                targetIndex = i;
                break;
            }
        }
        if (targetIndex < 0) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "节点不存在");
        }
        if (targetIndex > 0) {
            ConstructionNode prevNode = nodes.get(targetIndex - 1);
            if (prevNode.getClientConfirmed() == null || prevNode.getClientConfirmed() != 1) {
                throw new BusinessException(400, "上一节点尚未确认，无法上传照片");
            }
        }
        if (req.getImages() != null) {
            for (String url : req.getImages()) {
                nodePhotoMapper.insert(nodeId, url);
            }
        }
        return Result.success();
    }

    @GetMapping("/{id}/issues")
    @RequireRole({"client", "team"})
    public Result<List<Issue>> getIssues(@PathVariable Long id) {
        List<Issue> issues = issueMapper.findByOrderId(id);
        return Result.success(issues);
    }

    @PostMapping("/{id}/issues")
    @RequireRole({"client"})
    public Result<Map<String, Long>> submitIssue(@PathVariable Long id, @RequestBody IssueRequest req) {
        Issue issue = new Issue();
        issue.setOrderId(id);
        issue.setClientId(UserContext.getUserId());
        issue.setContent(req.getContent());
        issue.setStatus("processing");
        issueMapper.insert(issue);
        if (req.getImages() != null) {
            for (String url : req.getImages()) {
                issueImageMapper.insert(issue.getId(), url);
            }
        }
        return Result.success(Map.of("id", issue.getId()));
    }

    @PutMapping("/{id}/issues/{issueId}")
    @RequireRole({"team"})
    public Result<Void> handleIssue(@PathVariable Long id, @PathVariable Long issueId, @RequestBody HandleIssueRequest req) {
        issueMapper.updateReply(issueId, req.getStatus(), req.getReply());
        return Result.success();
    }

    @GetMapping("/{id}/messages")
    @RequireRole({"client", "team"})
    public Result<List<OrderMessage>> getOrderMessages(@PathVariable Long id) {
        List<OrderMessage> messages = orderMessageMapper.findByOrderId(id);
        return Result.success(messages);
    }

    @PostMapping("/{id}/messages")
    @RequireRole({"client", "team"})
    public Result<Map<String, Long>> sendOrderMessage(@PathVariable Long id, @RequestBody MessageRequest req) {
        OrderMessage msg = new OrderMessage();
        msg.setOrderId(id);
        msg.setSenderId(UserContext.getUserId());
        msg.setContent(req.getContent());
        orderMessageMapper.insert(msg);
        Long msgId = msg.getId() != null ? msg.getId() : 0L;
        return Result.success(Map.of("id", msgId));
    }

    @PutMapping("/{id}/nodes/{nodeId}")
    @RequireRole({"team"})
    public Result<Void> updateNode(@PathVariable Long id, @PathVariable Long nodeId, @RequestBody NodeRequest req) {
        ConstructionNode node = constructionNodeMapper.findById(nodeId);
        if (node == null || !node.getOrderId().equals(id)) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "节点不存在");
        }
        node.setName(req.getName());
        node.setPlanDate(req.getPlanDate());
        node.setPaymentPercent(req.getPaymentPercent());
        constructionNodeMapper.update(node);
        syncPaymentPlanForNode(id, node);
        return Result.success();
    }

    @DeleteMapping("/{id}/nodes/{nodeId}")
    @RequireRole({"client", "team"})
    public Result<Void> deleteNode(@PathVariable Long id, @PathVariable Long nodeId) {
        ConstructionNode node = constructionNodeMapper.findById(nodeId);
        if (node == null || !node.getOrderId().equals(id)) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "节点不存在");
        }
        paymentPlanMapper.deleteByNodeIdIfPending(nodeId);
        constructionNodeMapper.deleteById(nodeId);
        return Result.success();
    }

    @GetMapping("/{id}/nodes/{nodeId}/photos")
    @RequireRole({"client", "team"})
    public Result<List<String>> getNodePhotos(@PathVariable Long id, @PathVariable Long nodeId) {
        List<String> photos = nodePhotoMapper.findByNodeId(nodeId);
        return Result.success(photos);
    }

    @PostMapping("/{id}/complete")
    @RequireRole({"client", "admin"})
    public Result<Void> completeOrder(@PathVariable Long id) {
        Order order = orderMapper.findById(id);
        if (order == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "订单不存在");
        }
        if (!"in_progress".equals(order.getStatus())) {
            throw new BusinessException(400, "订单当前状态不允许完结，需为 in_progress");
        }
        List<ConstructionNode> nodes = constructionNodeMapper.findByOrderId(id);
        List<String> unconfirmed = nodes.stream()
                .filter(n -> !"pass".equals(n.getAcceptanceResult()))
                .map(ConstructionNode::getName)
                .collect(java.util.stream.Collectors.toList());
        if (!unconfirmed.isEmpty()) {
            throw new BusinessException(400, "以下节点尚未确认通过: " + String.join(", ", unconfirmed));
        }
        orderMapper.updateStatus(id, "completed");
        generateOrderFees(order);
        generateCommissionRecords(order);
        return Result.success();
    }

    private void tryAutoCompleteOrder(Long orderId) {
        List<ConstructionNode> nodes = constructionNodeMapper.findByOrderId(orderId);
        if (nodes.isEmpty()) return;
        boolean allPass = nodes.stream().allMatch(n -> "pass".equals(n.getAcceptanceResult()));
        if (!allPass) return;
        Order order = orderMapper.findById(orderId);
        if (order == null || !"in_progress".equals(order.getStatus())) return;
        orderMapper.updateStatus(orderId, "completed");
        generateOrderFees(order);
        generateCommissionRecords(order);
    }

    private void generateOrderFees(Order order) {
        if (orderFeeMapper.findByOrderId(order.getId()) != null) return;
        OrderFee fee = new OrderFee();
        fee.setOrderId(order.getId());
        fee.setBaseFee(0.0);
        fee.setSupervisionFee(0.0);
        fee.setDesignerCommission(0.0);
        fee.setTeamCommission(0.0);
        fee.setTotalFee(0.0);

        Map<String, Object> designerRule = commissionRuleMapper.findFirstByTargetType("designer");
        Map<String, Object> teamRule = commissionRuleMapper.findFirstByTargetType("team");

        Map<String, Object> baseFeeRule = feeRuleMapper.findByTypeAndArea("base", 100);
        Map<String, Object> supervisionFeeRule = feeRuleMapper.findByTypeAndArea("supervision", 100);

        if (baseFeeRule != null && baseFeeRule.get("fee") != null) {
            fee.setBaseFee(((Number) baseFeeRule.get("fee")).doubleValue());
        }
        if (supervisionFeeRule != null && supervisionFeeRule.get("fee") != null) {
            fee.setSupervisionFee(((Number) supervisionFeeRule.get("fee")).doubleValue());
        }
        double total = fee.getBaseFee() + fee.getSupervisionFee();
        if (designerRule != null && designerRule.get("rate") != null) {
            fee.setDesignerCommission(total * ((Number) designerRule.get("rate")).doubleValue());
        }
        if (teamRule != null && teamRule.get("rate") != null) {
            fee.setTeamCommission(total * ((Number) teamRule.get("rate")).doubleValue());
        }
        fee.setTotalFee(total);
        orderFeeMapper.insert(fee);
    }

    private void generateCommissionRecords(Order order) {
        // 团队佣金：基于施工报价
        Map<String, Object> constructionPlan = constructionPlanMapper.findByOrderId(order.getId());
        if (constructionPlan != null && constructionPlan.get("amount") != null) {
            double amount = ((Number) constructionPlan.get("amount")).doubleValue();
            Map<String, Object> teamRule = commissionRuleMapper.findFirstByTargetType("team");
            if (teamRule != null && teamRule.get("rate") != null) {
                double rate = ((Number) teamRule.get("rate")).doubleValue();
                double commission = amount * rate;
                User teamUser = userMapper.findById(order.getTeamId());
                String teamName = teamUser != null ? teamUser.getNickname() : "";
                commissionRecordMapper.insert(order.getId(), order.getTeamId(), "team", teamName, amount, rate, commission, "pending");
            }
        }

        // 设计师佣金：基于设计方案报价
        if (order.getPlanId() != null) {
            Plan plan = planMapper.findById(order.getPlanId());
            if (plan != null && plan.getPrice() != null) {
                double price = plan.getPrice();
                Map<String, Object> designerRule = commissionRuleMapper.findFirstByTargetType("designer");
                if (designerRule != null && designerRule.get("rate") != null) {
                    double rate = ((Number) designerRule.get("rate")).doubleValue();
                    double commission = price * rate;
                    User designer = userMapper.findById(plan.getDesignerId());
                    String designerName = designer != null ? designer.getNickname() : "";
                    commissionRecordMapper.insert(order.getId(), plan.getDesignerId(), "designer", designerName, price, rate, commission, "pending");
                }
            }
        }
    }

    @Data
    public static class ConstructionPlanRequest {
        private String startDate;
        private String endDate;
        private Double amount;
        private List<MilestoneItem> milestones;
    }

    @Data
    public static class MilestoneItem {
        private String name;
        private String plannedDate;
    }

    @Data
    public static class IssueRequest {
        private String content;
        private List<String> images;
    }

    @Data
    public static class HandleIssueRequest {
        private String status;
        private String reply;
    }

    @Data
    public static class ConfirmNodeRequest {
        private String result;
        private String comment;
    }

    @Data
    public static class NodeRequest {
        private String name;
        private String planDate;
        private String actualDate;
        private String status;
        private Double paymentPercent;
    }

    @Data
    public static class PhotosRequest {
        private List<String> images;
    }

    @Data
    public static class MessageRequest {
        private String content;
    }
}
