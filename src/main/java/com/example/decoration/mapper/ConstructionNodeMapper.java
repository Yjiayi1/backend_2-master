package com.example.decoration.mapper;

import com.example.decoration.entity.ConstructionNode;

import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ConstructionNodeMapper {

    @Insert("INSERT INTO construction_nodes (order_id, name, plan_date, actual_date, status, payment_percent) VALUES (#{orderId}, #{name}, #{planDate}, #{actualDate}, #{status}, #{paymentPercent})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ConstructionNode node);

    @Select("SELECT * FROM construction_nodes WHERE id=#{id}")
    ConstructionNode findById(Long id);

    @Select("SELECT * FROM construction_nodes WHERE order_id=#{orderId} ORDER BY created_at ASC")
    List<ConstructionNode> findByOrderId(Long orderId);

    @Update("UPDATE construction_nodes SET acceptance_result=#{acceptanceResult}, acceptance_comment=#{acceptanceComment} WHERE id=#{id}")
    int updateAcceptance(@Param("id") Long id, @Param("acceptanceResult") String acceptanceResult, @Param("acceptanceComment") String acceptanceComment);

    @Update("UPDATE construction_nodes SET client_confirmed=1 WHERE id=#{id}")
    int confirmByClient(Long id);

    @Select("SELECT COUNT(*) FROM construction_nodes WHERE order_id=#{orderId}")
    long countByOrderId(Long orderId);

    @Select("SELECT COUNT(*) FROM construction_nodes WHERE order_id=#{orderId} AND status='done'")
    long countDoneByOrderId(Long orderId);

    @Update("UPDATE construction_nodes SET name=#{name}, plan_date=#{planDate}, payment_percent=#{paymentPercent} WHERE id=#{id}")
    int update(ConstructionNode node);

    @Delete("DELETE FROM construction_nodes WHERE id=#{id}")
    int deleteById(Long id);
}
