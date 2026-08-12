package com.example.decoration.mapper;

import com.example.decoration.entity.PaymentPlan;

import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface PaymentPlanMapper {

    @Insert("INSERT INTO payment_plans (order_id, node_id, phase, amount, status) VALUES (#{orderId}, #{nodeId}, #{phase}, #{amount}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(PaymentPlan plan);

    @Select("SELECT * FROM payment_plans WHERE order_id=#{orderId} ORDER BY id ASC")
    List<PaymentPlan> findByOrderId(Long orderId);

    @Select("SELECT * FROM payment_plans WHERE id=#{id}")
    PaymentPlan findById(Long id);

    @Select("SELECT * FROM payment_plans WHERE node_id=#{nodeId}")
    PaymentPlan findByNodeId(Long nodeId);

    @Update("UPDATE payment_plans SET status=#{status} WHERE id=#{id}")
    int updateStatus(@Param("id") Long id, @Param("status") String status);

    @Delete("DELETE FROM payment_plans WHERE node_id=#{nodeId} AND status='pending'")
    int deleteByNodeIdIfPending(Long nodeId);

    @Update("UPDATE payment_plans SET amount=#{amount} WHERE node_id=#{nodeId} AND status='pending'")
    int updateAmountByNodeId(@Param("nodeId") Long nodeId, @Param("amount") Double amount);
}
