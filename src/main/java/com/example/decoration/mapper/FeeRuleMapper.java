package com.example.decoration.mapper;

import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface FeeRuleMapper {

    @Select("SELECT * FROM fee_rules WHERE type=#{type} AND area_min <= #{area} AND area_max > #{area} LIMIT 1")
    Map<String, Object> findByTypeAndArea(@Param("type") String type, @Param("area") double area);

    @Select("SELECT * FROM fee_rules WHERE type=#{type} ORDER BY area_min")
    List<Map<String, Object>> findByType(String type);

    @Insert("INSERT INTO fee_rules (type, area_min, area_max, fee) VALUES (#{type}, #{areaMin}, #{areaMax}, #{fee})")
    int insert(@Param("type") String type, @Param("areaMin") double areaMin, @Param("areaMax") double areaMax, @Param("fee") double fee);

    @Delete("DELETE FROM fee_rules WHERE type=#{type}")
    int deleteByType(String type);
}
