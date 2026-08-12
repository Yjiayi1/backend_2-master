package com.example.decoration.service;

import com.example.decoration.common.PageResult;
import com.example.decoration.entity.Work;

public interface DesignService {

    PageResult<Work> listDesigns(String style, String houseType, Double areaMin, Double areaMax, String status, int page, int pageSize, Long currentUserId);

    Work getDesignDetail(Long id, Long currentUserId);

    void favorite(Long userId, Long workId);

    void unfavorite(Long userId, Long workId);

    PageResult<Work> myFavorites(Long userId, int page, int pageSize);
}
