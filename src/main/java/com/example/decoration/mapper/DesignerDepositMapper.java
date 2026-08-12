package com.example.decoration.mapper;

import com.example.decoration.entity.DesignerDeposit;

import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface DesignerDepositMapper {

    @Insert("INSERT INTO designer_deposits (designer_id, amount, status) VALUES (#{designerId}, #{amount}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(DesignerDeposit deposit);

    @Select("SELECT * FROM designer_deposits WHERE designer_id=#{designerId}")
    DesignerDeposit findByDesignerId(Long designerId);

    @Update("UPDATE designer_deposits SET amount=#{amount}, updated_at=CURRENT_TIMESTAMP WHERE designer_id=#{designerId}")
    int updateAmount(@Param("designerId") Long designerId, @Param("amount") Double amount);

    @Select("SELECT * FROM designer_deposits ORDER BY updated_at DESC LIMIT #{offset}, #{pageSize}")
    List<DesignerDeposit> findAll(@Param("offset") int offset, @Param("pageSize") int pageSize);

    @Select("SELECT COUNT(*) FROM designer_deposits")
    long countAll();

    @Insert("INSERT INTO designer_deposit_logs (designer_id, type, amount, remark) VALUES (#{designerId}, #{type}, #{amount}, #{remark})")
    int insertLog(@Param("designerId") Long designerId, @Param("type") String type, @Param("amount") Double amount, @Param("remark") String remark);

    @Select("SELECT * FROM designer_deposit_logs WHERE designer_id=#{designerId} ORDER BY created_at DESC LIMIT #{offset}, #{pageSize}")
    List<Map<String, Object>> findLogsByDesignerId(@Param("designerId") Long designerId, @Param("offset") int offset, @Param("pageSize") int pageSize);

    @Select("SELECT COUNT(*) FROM designer_deposit_logs WHERE designer_id=#{designerId}")
    long countLogsByDesignerId(Long designerId);
}
