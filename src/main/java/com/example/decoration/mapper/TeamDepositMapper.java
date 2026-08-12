package com.example.decoration.mapper;

import com.example.decoration.entity.TeamDeposit;

import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface TeamDepositMapper {

    @Insert("INSERT INTO team_deposits (team_id, amount, status) VALUES (#{teamId}, #{amount}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(TeamDeposit deposit);

    @Select("SELECT * FROM team_deposits WHERE team_id=#{teamId}")
    TeamDeposit findByTeamId(Long teamId);

    @Update("UPDATE team_deposits SET amount=#{amount}, updated_at=CURRENT_TIMESTAMP WHERE team_id=#{teamId}")
    int updateAmount(@Param("teamId") Long teamId, @Param("amount") Double amount);

    @Select("SELECT * FROM team_deposits ORDER BY updated_at DESC LIMIT #{offset}, #{pageSize}")
    List<TeamDeposit> findAll(@Param("offset") int offset, @Param("pageSize") int pageSize);

    @Select("SELECT COUNT(*) FROM team_deposits")
    long countAll();

    @Insert("INSERT INTO deposit_logs (team_id, type, amount, remark) VALUES (#{teamId}, #{type}, #{amount}, #{remark})")
    int insertLog(@Param("teamId") Long teamId, @Param("type") String type, @Param("amount") Double amount, @Param("remark") String remark);

    @Select("SELECT * FROM deposit_logs WHERE team_id=#{teamId} ORDER BY created_at DESC LIMIT #{offset}, #{pageSize}")
    List<java.util.Map<String, Object>> findLogsByTeamId(@Param("teamId") Long teamId, @Param("offset") int offset, @Param("pageSize") int pageSize);

    @Select("SELECT COUNT(*) FROM deposit_logs WHERE team_id=#{teamId}")
    long countLogsByTeamId(Long teamId);
}
