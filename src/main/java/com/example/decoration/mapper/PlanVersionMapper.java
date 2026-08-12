package com.example.decoration.mapper;

import com.example.decoration.entity.PlanVersion;

import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface PlanVersionMapper {

    @Insert("INSERT INTO plan_versions (plan_id, version_no, description) VALUES (#{planId}, #{versionNo}, #{description})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(PlanVersion version);

    @Select("SELECT * FROM plan_versions WHERE plan_id=#{planId} ORDER BY version_no ASC")
    List<PlanVersion> findByPlanId(Long planId);

    @Select("SELECT * FROM plan_versions WHERE id=#{id}")
    PlanVersion findById(Long id);

    @Select("SELECT COALESCE(MAX(version_no), 0) FROM plan_versions WHERE plan_id=#{planId}")
    int getMaxVersionNo(Long planId);
}
