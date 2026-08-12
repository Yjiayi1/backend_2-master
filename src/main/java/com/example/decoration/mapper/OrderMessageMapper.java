package com.example.decoration.mapper;

import com.example.decoration.entity.OrderMessage;

import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface OrderMessageMapper {

    @Insert("INSERT INTO order_messages (order_id, sender_id, content) VALUES (#{orderId}, #{senderId}, #{content})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(OrderMessage message);

    @Select("SELECT m.*, u.nickname AS sender_name, u.avatar AS sender_avatar FROM order_messages m LEFT JOIN users u ON m.sender_id = u.id WHERE m.order_id = #{orderId} ORDER BY m.created_at ASC")
    List<OrderMessage> findByOrderId(Long orderId);
}
