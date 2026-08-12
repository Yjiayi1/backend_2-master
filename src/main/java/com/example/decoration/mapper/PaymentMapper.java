package com.example.decoration.mapper;

import com.example.decoration.entity.Payment;

import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface PaymentMapper {

    @Insert("INSERT INTO payments (payment_plan_id, order_id, payer_id, receiver_id, amount, status, type, plan_id) VALUES (#{paymentPlanId}, #{orderId}, #{payerId}, #{receiverId}, #{amount}, #{status}, #{type}, #{planId})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Payment payment);

    @Select("SELECT * FROM payments WHERE plan_id=#{planId} AND type='design'")
    Payment findByPlanId(Long planId);

    @Select("SELECT * FROM payments WHERE order_id=#{orderId} ORDER BY created_at ASC")
    List<Payment> findByOrderId(Long orderId);

    @Select("SELECT * FROM payments WHERE id=#{id}")
    Payment findById(Long id);

    @Select("SELECT * FROM payments WHERE payment_plan_id=#{paymentPlanId}")
    Payment findByPaymentPlanId(Long paymentPlanId);

    @Update("UPDATE payments SET status='confirmed', confirmed_at=CURRENT_TIMESTAMP WHERE id=#{id}")
    int confirm(Long id);

    @Select("SELECT * FROM payments WHERE receiver_id=#{receiverId} AND status=#{status} ORDER BY created_at DESC")
    List<Payment> findByReceiverAndStatus(@Param("receiverId") Long receiverId, @Param("status") String status);

    @Select("SELECT * FROM payments WHERE payer_id=#{payerId} AND status=#{status} ORDER BY created_at DESC")
    List<Payment> findByPayerAndStatus(@Param("payerId") Long payerId, @Param("status") String status);
}
