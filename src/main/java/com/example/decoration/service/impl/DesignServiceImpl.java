package com.example.decoration.service.impl;

import com.example.decoration.common.BusinessException;
import com.example.decoration.common.ErrorCode;
import com.example.decoration.common.PageResult;
import com.example.decoration.entity.Work;
import com.example.decoration.mapper.FavoriteMapper;
import com.example.decoration.mapper.WorkImageMapper;
import com.example.decoration.mapper.WorkMapper;
import com.example.decoration.mapper.WorkTagMapper;
import com.example.decoration.service.DesignService;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class DesignServiceImpl implements DesignService {

    private final WorkMapper workMapper;
    private final FavoriteMapper favoriteMapper;
    private final WorkImageMapper workImageMapper;
    private final WorkTagMapper workTagMapper;

    public DesignServiceImpl(WorkMapper workMapper, FavoriteMapper favoriteMapper, WorkImageMapper workImageMapper, WorkTagMapper workTagMapper) {
        this.workMapper = workMapper;
        this.favoriteMapper = favoriteMapper;
        this.workImageMapper = workImageMapper;
        this.workTagMapper = workTagMapper;
    }

    @Override
    public PageResult<Work> listDesigns(String style, String houseType, Double areaMin, Double areaMax, String status, int page, int pageSize, Long currentUserId) {
        int offset = (page - 1) * pageSize;
        List<Work> list = workMapper.findByCondition(style, houseType, areaMin, areaMax, status, offset, pageSize);
        long total = workMapper.countByCondition(style, houseType, areaMin, areaMax, status);

        list.forEach(work -> {
            List<String> images = workImageMapper.findUrlsByWorkId(work.getId());
            work.setImages(images);
            if (work.getCover() == null && !images.isEmpty()) {
                work.setCover(images.get(0));
            }
        });

        if (currentUserId != null) {
            List<Long> favoriteIds = favoriteMapper.findWorkIdsByUserId(currentUserId);
            list.forEach(work -> work.setFavorite(favoriteIds.contains(work.getId())));
        }

        return PageResult.of(list, total, page, pageSize);
    }

    @Override
    public Work getDesignDetail(Long id, Long currentUserId) {
        Work work = workMapper.findById(id);
        if (work == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "设计图不存在");
        }
        List<String> images = workImageMapper.findUrlsByWorkId(work.getId());
        work.setImages(images);
        if (work.getCover() == null && !images.isEmpty()) {
            work.setCover(images.get(0));
        }
        if (currentUserId != null) {
            work.setFavorite(favoriteMapper.exists(currentUserId, id) > 0);
        }
        return work;
    }

    @Override
    public void favorite(Long userId, Long workId) {
        Work work = workMapper.findById(workId);
        if (work == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "设计图不存在");
        }
        if (favoriteMapper.exists(userId, workId) > 0) {
            throw new BusinessException(ErrorCode.CONFLICT, "已收藏过该设计图");
        }
        favoriteMapper.insert(userId, workId);
    }

    @Override
    public void unfavorite(Long userId, Long workId) {
        favoriteMapper.delete(userId, workId);
    }

    @Override
    public PageResult<Work> myFavorites(Long userId, int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        List<Long> workIds = favoriteMapper.findWorkIdsByUserIdPaged(userId, offset, pageSize);
        long total = favoriteMapper.countByUserId(userId);

        List<Work> list = new ArrayList<>();
        for (Long workId : workIds) {
            Work work = workMapper.findById(workId);
            if (work != null) {
                work.setFavorite(true);
                List<String> images = workImageMapper.findUrlsByWorkId(work.getId());
                work.setImages(images);
                if (work.getCover() == null && !images.isEmpty()) {
                    work.setCover(images.get(0));
                }
                list.add(work);
            }
        }
        return PageResult.of(list, total, page, pageSize);
    }
}
