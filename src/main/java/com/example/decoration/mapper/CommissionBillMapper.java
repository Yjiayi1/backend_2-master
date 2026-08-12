package com.example.decoration.mapper;

import com.example.decoration.entity.CommissionBill;

import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CommissionBillMapper {

    @Insert("INSERT INTO commission_bills (team_id, month, total, status) VALUES (#{teamId}, #{month}, #{total}, #{status}) ON DUPLICATE KEY UPDATE total = total + #{total}")
    int insertOrAccumulate(CommissionBill bill);

    @Select("SELECT * FROM commission_bills WHERE team_id=#{teamId} ORDER BY month DESC LIMIT #{offset}, #{pageSize}")
    List<CommissionBill> findByTeamId(@Param("teamId") Long teamId, @Param("offset") int offset, @Param("pageSize") int pageSize);

    @Select("SELECT COUNT(*) FROM commission_bills WHERE team_id=#{teamId}")
    long countByTeamId(Long teamId);

    @Select("SELECT * FROM commission_bills WHERE status=#{status} ORDER BY month DESC LIMIT #{offset}, #{pageSize}")
    List<CommissionBill> findByStatus(@Param("status") String status, @Param("offset") int offset, @Param("pageSize") int pageSize);

    @Select("SELECT COUNT(*) FROM commission_bills WHERE status=#{status}")
    long countByStatus(String status);

    @Select("SELECT * FROM commission_bills ORDER BY created_at DESC LIMIT #{offset}, #{pageSize}")
    List<CommissionBill> findAll(@Param("offset") int offset, @Param("pageSize") int pageSize);

    @Select("SELECT COUNT(*) FROM commission_bills")
    long countAll();

    @Update("UPDATE commission_bills SET status='settled', settled_at=CURRENT_TIMESTAMP WHERE id=#{id}")
    int settle(Long id);

    @Select("SELECT * FROM commission_bills WHERE id=#{id}")
    CommissionBill findById(Long id);
}
