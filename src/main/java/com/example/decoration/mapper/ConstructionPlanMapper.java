package com.example.decoration.mapper;

import org.apache.ibatis.annotations.*;

import java.util.Map;

@Mapper
public interface ConstructionPlanMapper {

    @Insert("INSERT INTO construction_plans (order_id, start_date, end_date, amount) VALUES (#{orderId}, #{startDate}, #{endDate}, #{amount})")
    int insert(@Param("orderId") Long orderId, @Param("startDate") String startDate, @Param("endDate") String endDate, @Param("amount") Double amount);

    @Select("SELECT * FROM construction_plans WHERE order_id=#{orderId} ORDER BY id DESC LIMIT 1")
    Map<String, Object> findByOrderId(Long orderId);

    @Update("UPDATE construction_plans SET confirmed_at=CURRENT_TIMESTAMP WHERE order_id=#{orderId}")
    int confirm(Long orderId);
}
