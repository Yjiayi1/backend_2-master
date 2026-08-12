package com.example.decoration.service.impl;

import com.example.decoration.common.BusinessException;
import com.example.decoration.common.ErrorCode;
import com.example.decoration.common.PageResult;
import com.example.decoration.common.RequirementStatus;
import com.example.decoration.entity.Requirement;
import com.example.decoration.mapper.RequirementMapper;
import com.example.decoration.mapper.RequirementPhotoMapper;
import com.example.decoration.service.RequirementService;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RequirementServiceImpl implements RequirementService {

    private final RequirementMapper requirementMapper;
    private final RequirementPhotoMapper requirementPhotoMapper;

    public RequirementServiceImpl(RequirementMapper requirementMapper, RequirementPhotoMapper requirementPhotoMapper) {
        this.requirementMapper = requirementMapper;
        this.requirementPhotoMapper = requirementPhotoMapper;
    }

    @Override
    public Long submit(Requirement requirement, List<String> photos) {
        requirement.setStatus("open");
        requirementMapper.insert(requirement);

        if (photos != null) {
            for (String url : photos) {
                requirementPhotoMapper.insert(requirement.getId(), url);
            }
        }
        return requirement.getId();
    }

    @Override
    public PageResult<Requirement> list(Long userId, String role, int page, int pageSize) {
        return list(userId, role, null, null, page, pageSize);
    }

    @Override
    public PageResult<Requirement> list(Long userId, String role, String status, Long teamId, int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        List<Requirement> list = requirementMapper.findByCondition(userId, role, status, teamId, offset, pageSize);
        long total = requirementMapper.countByCondition(userId, role, status, teamId);
        return PageResult.of(list, total, page, pageSize);
    }

    @Override
    public Requirement getById(Long id) {
        Requirement requirement = requirementMapper.findById(id);
        if (requirement == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "需求不存在");
        }
        return requirement;
    }

    @Override
    public void updateStatus(Long id, Long userId, String role, String status) {
        RequirementStatus target = RequirementStatus.fromString(status);
        if (target == null) {
            throw new BusinessException(400, "非法状态值");
        }

        Requirement requirement = requirementMapper.findById(id);
        if (requirement == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "需求不存在");
        }
        if ("client".equals(role) && !requirement.getClientId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权操作");
        }

        RequirementStatus current = RequirementStatus.fromString(requirement.getStatus());
        if (current == null) {
            current = RequirementStatus.OPEN;
        }
        if (!current.canTransitionTo(target)) {
            throw new BusinessException(400, "不允许的状态流转: " + current + " -> " + target);
        }

        requirementMapper.updateStatus(id, target.name().toLowerCase());
    }

    @Override
    public void update(Long id, Long userId, Requirement updated) {
        Requirement requirement = requirementMapper.findById(id);
        if (requirement == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "需求不存在");
        }
        if (!requirement.getClientId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权操作");
        }
        updated.setId(id);
        requirementMapper.update(updated);
    }

    @Override
    public void delete(Long id, Long userId) {
        Requirement requirement = requirementMapper.findById(id);
        if (requirement == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "需求不存在");
        }
        if (!requirement.getClientId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权操作");
        }
        requirementMapper.deleteById(id);
    }
}
