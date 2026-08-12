package com.example.decoration.service.impl;

import com.example.decoration.common.BusinessException;
import com.example.decoration.common.ErrorCode;
import com.example.decoration.common.PageResult;
import com.example.decoration.entity.Payment;
import com.example.decoration.entity.Plan;
import com.example.decoration.entity.PlanComment;
import com.example.decoration.entity.PlanVersion;
import com.example.decoration.entity.Requirement;
import com.example.decoration.mapper.PaymentMapper;
import com.example.decoration.mapper.PlanCommentMapper;
import com.example.decoration.mapper.PlanMapper;
import com.example.decoration.mapper.PlanVersionImageMapper;
import com.example.decoration.mapper.PlanVersionMapper;
import com.example.decoration.mapper.RequirementMapper;
import com.example.decoration.mapper.CooperationMapper;
import com.example.decoration.entity.Cooperation;
import com.example.decoration.service.PlanService;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PlanServiceImpl implements PlanService {

    private final PlanMapper planMapper;
    private final PlanVersionMapper planVersionMapper;
    private final PlanVersionImageMapper planVersionImageMapper;
    private final PlanCommentMapper planCommentMapper;
    private final PaymentMapper paymentMapper;
    private final RequirementMapper requirementMapper;
    private final CooperationMapper cooperationMapper;

    public PlanServiceImpl(PlanMapper planMapper, PlanVersionMapper planVersionMapper, PlanVersionImageMapper planVersionImageMapper, PlanCommentMapper planCommentMapper, PaymentMapper paymentMapper, RequirementMapper requirementMapper, CooperationMapper cooperationMapper) {
        this.planMapper = planMapper;
        this.planVersionMapper = planVersionMapper;
        this.planVersionImageMapper = planVersionImageMapper;
        this.planCommentMapper = planCommentMapper;
        this.paymentMapper = paymentMapper;
        this.requirementMapper = requirementMapper;
        this.cooperationMapper = cooperationMapper;
    }

    @Override
    public Long submit(Plan plan) {
        plan.setStatus("submitted");
        planMapper.insert(plan);

        PlanVersion version = new PlanVersion();
        version.setPlanId(plan.getId());
        version.setVersionNo(1);
        version.setDescription(plan.getDescription());
        planVersionMapper.insert(version);

        return plan.getId();
    }

    @Override
    public Plan getById(Long id) {
        Plan plan = planMapper.findById(id);
        if (plan == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "方案不存在");
        }
        return plan;
    }

    @Override
    public PageResult<Plan> listByRequirement(Long requirementId, int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        List<Plan> list = planMapper.findByRequirementId(requirementId, offset, pageSize);
        long total = planMapper.countByRequirementId(requirementId);
        return PageResult.of(list, total, page, pageSize);
    }

    @Override
    public void addRenderings(Long planId, Long designerId, List<String> images) {
        Plan plan = checkPlanOwnership(planId, designerId);
        int maxVersion = planVersionMapper.getMaxVersionNo(planId);
        List<PlanVersion> versions = planVersionMapper.findByPlanId(planId);
        PlanVersion latest = versions.stream().filter(v -> v.getVersionNo() == maxVersion).findFirst().orElse(null);
        if (latest != null) {
            for (String url : images) {
                planVersionImageMapper.insert(latest.getId(), url, "rendering");
            }
        }
    }

    @Override
    public void addLayouts(Long planId, Long designerId, List<String> images) {
        Plan plan = checkPlanOwnership(planId, designerId);
        int maxVersion = planVersionMapper.getMaxVersionNo(planId);
        List<PlanVersion> versions = planVersionMapper.findByPlanId(planId);
        PlanVersion latest = versions.stream().filter(v -> v.getVersionNo() == maxVersion).findFirst().orElse(null);
        if (latest != null) {
            for (String url : images) {
                planVersionImageMapper.insert(latest.getId(), url, "layout");
            }
        }
    }

    @Override
    public Long addVersion(Long planId, Long designerId, String description, List<String> images) {
        checkPlanOwnership(planId, designerId);
        planMapper.updateStatus(planId, "revising");

        int nextVersion = planVersionMapper.getMaxVersionNo(planId) + 1;
        PlanVersion version = new PlanVersion();
        version.setPlanId(planId);
        version.setVersionNo(nextVersion);
        version.setDescription(description);
        planVersionMapper.insert(version);

        if (images != null) {
            for (String url : images) {
                planVersionImageMapper.insert(version.getId(), url, "rendering");
            }
        }
        return version.getId();
    }

    @Override
    public List<PlanVersion> getVersions(Long planId) {
        List<PlanVersion> versions = planVersionMapper.findByPlanId(planId);
        for (PlanVersion v : versions) {
            v.setImages(planVersionImageMapper.findByVersionId(v.getId()));
        }
        return versions;
    }

    @Override
    public void addComment(Long planId, Long versionId, Long clientId, String content) {
        PlanComment comment = new PlanComment();
        comment.setPlanVersionId(versionId);
        comment.setClientId(clientId);
        comment.setContent(content);
        planCommentMapper.insert(comment);
    }

    @Override
    public List<PlanComment> getComments(Long planId, Long versionId) {
        return planCommentMapper.findByVersionId(versionId);
    }

    @Override
    public void confirm(Long planId, Long clientId) {
        Plan plan = planMapper.findById(planId);
        if (plan == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "方案不存在");
        }
        planMapper.updateStatus(planId, "confirmed");
        generateDesignPayment(plan, clientId);
    }

    @Override
    public void confirmVersion(Long planId, Long versionId, Long clientId) {
        Plan plan = planMapper.findById(planId);
        if (plan == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "方案不存在");
        }
        PlanVersion version = planVersionMapper.findById(versionId);
        if (version == null || !version.getPlanId().equals(planId)) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "版本不存在");
        }
        planMapper.updateFinalVersion(planId, versionId);
        generateDesignPayment(plan, clientId);
        if (plan.getRequirementId() != null) {
            Cooperation coop = cooperationMapper.findAcceptedDesignerByRequirementId(plan.getRequirementId());
            if (coop != null) {
                cooperationMapper.updateStatus(coop.getId(), "completed");
            }
        }
    }

    private void generateDesignPayment(Plan plan, Long clientId) {
        if (plan.getPrice() == null || plan.getPrice() <= 0) return;
        try {
            Payment existing = paymentMapper.findByPlanId(plan.getId());
            if (existing != null) return;

            Requirement requirement = requirementMapper.findById(plan.getRequirementId());
            Long actualClientId = clientId;
            if (requirement != null) {
                actualClientId = requirement.getClientId();
            }

            Payment payment = new Payment();
            payment.setPaymentPlanId(null);
            payment.setOrderId(null);
            payment.setPlanId(plan.getId());
            payment.setPayerId(actualClientId);
            payment.setReceiverId(plan.getDesignerId());
            payment.setAmount(plan.getPrice());
            payment.setStatus("pending");
            payment.setType("design");
            paymentMapper.insert(payment);
        } catch (Exception e) {
            // 付款生成失败不影响方案确认
        }
    }

    private Plan checkPlanOwnership(Long planId, Long designerId) {
        Plan plan = planMapper.findById(planId);
        if (plan == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "方案不存在");
        }
        if (!plan.getDesignerId().equals(designerId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权操作他人方案");
        }
        return plan;
    }
}
