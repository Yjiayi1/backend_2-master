package com.example.decoration.mapper;

import com.example.decoration.entity.Order;

import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface OrderMapper {

    @Insert("INSERT INTO orders (cooperation_id, client_id, plan_id, team_id, requirement_id, status) VALUES (#{cooperationId}, #{clientId}, #{planId}, #{teamId}, #{requirementId}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Order order);

    @Select("SELECT * FROM orders WHERE id=#{id}")
    Order findById(Long id);

    @Select("SELECT * FROM orders WHERE cooperation_id=#{cooperationId} LIMIT 1")
    Order findByCooperationId(Long cooperationId);

    @Select("SELECT * FROM orders WHERE client_id=#{clientId} ORDER BY created_at DESC LIMIT #{offset}, #{pageSize}")
    List<Order> findByClientId(@Param("clientId") Long clientId, @Param("offset") int offset, @Param("pageSize") int pageSize);

    @Select("SELECT COUNT(*) FROM orders WHERE client_id=#{clientId}")
    long countByClientId(Long clientId);

    @Select("SELECT * FROM orders WHERE client_id=#{clientId} AND status=#{status} ORDER BY created_at DESC LIMIT #{offset}, #{pageSize}")
    List<Order> findByClientIdAndStatus(@Param("clientId") Long clientId, @Param("status") String status, @Param("offset") int offset, @Param("pageSize") int pageSize);

    @Select("SELECT COUNT(*) FROM orders WHERE client_id=#{clientId} AND status=#{status}")
    long countByClientIdAndStatus(@Param("clientId") Long clientId, @Param("status") String status);

    @Select("SELECT * FROM orders WHERE team_id=#{teamId} ORDER BY created_at DESC LIMIT #{offset}, #{pageSize}")
    List<Order> findByTeamId(@Param("teamId") Long teamId, @Param("offset") int offset, @Param("pageSize") int pageSize);

    @Select("SELECT COUNT(*) FROM orders WHERE team_id=#{teamId}")
    long countByTeamId(Long teamId);

    @Select("SELECT * FROM orders WHERE team_id=#{teamId} AND status=#{status} ORDER BY created_at DESC LIMIT #{offset}, #{pageSize}")
    List<Order> findByTeamIdAndStatus(@Param("teamId") Long teamId, @Param("status") String status, @Param("offset") int offset, @Param("pageSize") int pageSize);

    @Select("SELECT COUNT(*) FROM orders WHERE team_id=#{teamId} AND status=#{status}")
    long countByTeamIdAndStatus(@Param("teamId") Long teamId, @Param("status") String status);

    @Select("SELECT * FROM orders WHERE status=#{status} ORDER BY created_at DESC LIMIT #{offset}, #{pageSize}")
    List<Order> findByStatus(@Param("status") String status, @Param("offset") int offset, @Param("pageSize") int pageSize);

    @Select("SELECT COUNT(*) FROM orders WHERE status=#{status}")
    long countByStatus(String status);

    @Select("SELECT * FROM orders ORDER BY created_at DESC LIMIT #{offset}, #{pageSize}")
    List<Order> findAll(@Param("offset") int offset, @Param("pageSize") int pageSize);

    @Select("SELECT COUNT(*) FROM orders")
    long countAll();

    @Update("UPDATE orders SET status=#{status}, updated_at=CURRENT_TIMESTAMP WHERE id=#{id}")
    int updateStatus(@Param("id") Long id, @Param("status") String status);

    @Select("SELECT COUNT(*) FROM orders WHERE team_id=#{teamId} AND status='in_progress'")
    long countInProgressByTeamId(Long teamId);

    @Select("SELECT COUNT(*) FROM orders WHERE created_at >= #{startDate} AND created_at <= #{endDate}")
    long countByDateRange(@Param("startDate") String startDate, @Param("endDate") String endDate);

    @Select("SELECT o.id, o.status, o.created_at, u.nickname AS client_name, cp.amount FROM orders o LEFT JOIN users u ON o.client_id = u.id LEFT JOIN construction_plans cp ON o.id = cp.order_id WHERE o.team_id = #{teamId} ORDER BY o.created_at DESC")
    List<Map<String, Object>> findByTeamIdWithDetail(Long teamId);
}
