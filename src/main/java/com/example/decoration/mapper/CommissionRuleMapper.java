package com.example.decoration.mapper;

import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface CommissionRuleMapper {

    @Select("SELECT * FROM commission_rules WHERE target_type=#{targetType} ORDER BY area_min")
    List<Map<String, Object>> findByTargetType(String targetType);

    @Insert("INSERT INTO commission_rules (target_type, area_min, area_max, rate) VALUES (#{targetType}, #{areaMin}, #{areaMax}, #{rate})")
    int insert(@Param("targetType") String targetType, @Param("areaMin") Double areaMin, @Param("areaMax") Double areaMax, @Param("rate") double rate);

    @Delete("DELETE FROM commission_rules WHERE target_type=#{targetType}")
    int deleteByTargetType(String targetType);

    @Select("SELECT * FROM commission_rules WHERE target_type=#{targetType} LIMIT 1")
    Map<String, Object> findFirstByTargetType(String targetType);
}
