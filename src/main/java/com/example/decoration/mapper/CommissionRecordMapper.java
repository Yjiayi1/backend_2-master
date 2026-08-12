package com.example.decoration.mapper;

import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface CommissionRecordMapper {

    @Insert("INSERT INTO commission_records (order_id, target_id, target_type, target_name, order_amount, rate, commission, status) VALUES (#{orderId}, #{targetId}, #{targetType}, #{targetName}, #{orderAmount}, #{rate}, #{commission}, #{status})")
    int insert(@Param("orderId") Long orderId, @Param("targetId") Long targetId, @Param("targetType") String targetType, @Param("targetName") String targetName, @Param("orderAmount") double orderAmount, @Param("rate") double rate, @Param("commission") double commission, @Param("status") String status);

    @Select("SELECT * FROM commission_records WHERE id = #{id}")
    Map<String, Object> findById(Long id);

    @Update("UPDATE commission_records SET status = 'confirmed', confirmed_at = CURRENT_TIMESTAMP WHERE id = #{id}")
    int confirm(Long id);

    List<Map<String, Object>> findByStatus(@Param("status") String status, @Param("offset") int offset, @Param("pageSize") int pageSize);

    long countByStatus(@Param("status") String status);
}
