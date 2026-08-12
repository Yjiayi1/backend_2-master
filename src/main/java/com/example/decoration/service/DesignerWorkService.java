package com.example.decoration.service;

import com.example.decoration.common.PageResult;
import com.example.decoration.entity.Work;

import java.util.List;

public interface DesignerWorkService {

    Long create(Work work, List<String> images);

    void update(Work work, List<String> images);

    void delete(Long id, Long designerId);

    void updateTags(Long id, Long designerId, List<String> tags);

    PageResult<Work> myWorks(Long designerId, int page, int pageSize);
}
