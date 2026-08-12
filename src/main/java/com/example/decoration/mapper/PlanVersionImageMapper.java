package com.example.decoration.mapper;

import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface PlanVersionImageMapper {

    @Insert("INSERT INTO plan_version_images (plan_version_id, url, type) VALUES (#{planVersionId}, #{url}, #{type})")
    int insert(@Param("planVersionId") Long planVersionId, @Param("url") String url, @Param("type") String type);

    @Select("SELECT url, type FROM plan_version_images WHERE plan_version_id=#{planVersionId}")
    List<Map<String, String>> findByVersionId(Long planVersionId);

    @Select("SELECT url FROM plan_version_images WHERE plan_version_id=#{planVersionId} AND type=#{type}")
    List<String> findUrlsByVersionIdAndType(@Param("planVersionId") Long planVersionId, @Param("type") String type);
}
