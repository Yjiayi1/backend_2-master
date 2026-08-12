package com.example.decoration.mapper;

import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface ConstructionMilestoneMapper {

    @Insert("INSERT INTO construction_milestones (construction_plan_id, name, planned_date) VALUES (#{planId}, #{name}, #{plannedDate})")
    int insert(@Param("planId") Long planId, @Param("name") String name, @Param("plannedDate") String plannedDate);

    @Select("SELECT * FROM construction_milestones WHERE construction_plan_id=#{planId} ORDER BY planned_date")
    List<Map<String, Object>> findByPlanId(Long planId);
}
