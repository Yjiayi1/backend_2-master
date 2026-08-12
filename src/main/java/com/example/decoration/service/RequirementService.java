package com.example.decoration.service;

import com.example.decoration.common.PageResult;
import com.example.decoration.entity.Requirement;

import java.util.List;

public interface RequirementService {

    Long submit(Requirement requirement, List<String> photos);

    PageResult<Requirement> list(Long userId, String role, int page, int pageSize);

    PageResult<Requirement> list(Long userId, String role, String status, Long teamId, int page, int pageSize);

    Requirement getById(Long id);

    void updateStatus(Long id, Long userId, String role, String status);

    void update(Long id, Long userId, Requirement requirement);

    void delete(Long id, Long userId);
}
