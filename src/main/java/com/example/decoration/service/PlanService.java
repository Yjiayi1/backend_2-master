package com.example.decoration.service;

import com.example.decoration.common.PageResult;
import com.example.decoration.entity.Plan;
import com.example.decoration.entity.PlanComment;
import com.example.decoration.entity.PlanVersion;

import java.util.List;

public interface PlanService {

    Long submit(Plan plan);

    Plan getById(Long id);

    PageResult<Plan> listByRequirement(Long requirementId, int page, int pageSize);

    void addRenderings(Long planId, Long designerId, List<String> images);

    void addLayouts(Long planId, Long designerId, List<String> images);

    Long addVersion(Long planId, Long designerId, String description, List<String> images);

    List<PlanVersion> getVersions(Long planId);

    void addComment(Long planId, Long versionId, Long clientId, String content);

    List<PlanComment> getComments(Long planId, Long versionId);

    void confirm(Long planId, Long clientId);

    void confirmVersion(Long planId, Long versionId, Long clientId);
}
