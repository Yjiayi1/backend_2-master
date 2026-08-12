package com.example.decoration.service.impl;

import com.example.decoration.common.BusinessException;
import com.example.decoration.common.ErrorCode;
import com.example.decoration.common.PageResult;
import com.example.decoration.entity.Work;
import com.example.decoration.mapper.WorkImageMapper;
import com.example.decoration.mapper.WorkMapper;
import com.example.decoration.mapper.WorkTagMapper;
import com.example.decoration.service.DesignerWorkService;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DesignerWorkServiceImpl implements DesignerWorkService {

    private final WorkMapper workMapper;
    private final WorkImageMapper workImageMapper;
    private final WorkTagMapper workTagMapper;

    public DesignerWorkServiceImpl(WorkMapper workMapper, WorkImageMapper workImageMapper, WorkTagMapper workTagMapper) {
        this.workMapper = workMapper;
        this.workImageMapper = workImageMapper;
        this.workTagMapper = workTagMapper;
    }

    @Override
    public Long create(Work work, List<String> images) {
        work.setReviewStatus("pending");
        if (work.getStatus() == null) {
            work.setStatus("published");
        }
        workMapper.insert(work);

        if (images != null) {
            for (int i = 0; i < images.size(); i++) {
                workImageMapper.insert(work.getId(), images.get(i), i);
            }
        }
        return work.getId();
    }

    @Override
    public void update(Work work, List<String> images) {
        Work existing = workMapper.findById(work.getId());
        if (existing == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "作品不存在");
        }
        if (!existing.getDesignerId().equals(work.getDesignerId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权操作他人作品");
        }
        workMapper.update(work);

        if (images != null) {
            workImageMapper.deleteByWorkId(work.getId());
            for (int i = 0; i < images.size(); i++) {
                workImageMapper.insert(work.getId(), images.get(i), i);
            }
        }
    }

    @Override
    public void delete(Long id, Long designerId) {
        Work existing = workMapper.findById(id);
        if (existing == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "作品不存在");
        }
        if (!existing.getDesignerId().equals(designerId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权操作他人作品");
        }
        workMapper.deleteById(id);
    }

    @Override
    public void updateTags(Long id, Long designerId, List<String> tags) {
        Work existing = workMapper.findById(id);
        if (existing == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "作品不存在");
        }
        if (!existing.getDesignerId().equals(designerId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权操作他人作品");
        }
        workTagMapper.deleteByWorkId(id);
        if (tags != null) {
            for (String tag : tags) {
                workTagMapper.insert(id, tag);
            }
        }
    }

    @Override
    public PageResult<Work> myWorks(Long designerId, int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        List<Work> list = workMapper.findByDesignerId(designerId, offset, pageSize);
        for (Work w : list) {
            w.setImages(workImageMapper.findUrlsByWorkId(w.getId()));
        }
        long total = workMapper.countByDesignerId(designerId);
        return PageResult.of(list, total, page, pageSize);
    }
}
