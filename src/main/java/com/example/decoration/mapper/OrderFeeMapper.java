package com.example.decoration.mapper;

import com.example.decoration.entity.OrderFee;

import org.apache.ibatis.annotations.*;

import java.util.Map;

@Mapper
public interface OrderFeeMapper {

    @Insert("INSERT INTO order_fees (order_id, base_fee, supervision_fee, designer_commission, team_commission, total_fee) VALUES (#{orderId}, #{baseFee}, #{supervisionFee}, #{designerCommission}, #{teamCommission}, #{totalFee})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(OrderFee fee);

    @Select("SELECT * FROM order_fees WHERE order_id=#{orderId}")
    OrderFee findByOrderId(Long orderId);

    @Select("SELECT COALESCE(SUM(base_fee),0) AS totalBaseFee, COALESCE(SUM(supervision_fee),0) AS totalSupervisionFee, COALESCE(SUM(total_fee),0) AS totalFee FROM order_fees")
    Map<String, Object> sumRevenue();

    @Select("SELECT COALESCE(SUM(designer_commission),0) AS totalDesignerCommission, COALESCE(SUM(team_commission),0) AS totalTeamCommission FROM order_fees")
    Map<String, Object> sumCommission();
}
