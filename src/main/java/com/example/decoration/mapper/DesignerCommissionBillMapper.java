package com.example.decoration.mapper;

import com.example.decoration.entity.DesignerCommissionBill;

import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface DesignerCommissionBillMapper {

    @Insert("INSERT INTO designer_commission_bills (designer_id, month, total, status) VALUES (#{designerId}, #{month}, #{total}, #{status}) ON DUPLICATE KEY UPDATE total = total + #{total}")
    int insertOrAccumulate(DesignerCommissionBill bill);

    @Select("SELECT * FROM designer_commission_bills WHERE designer_id=#{designerId} ORDER BY month DESC LIMIT #{offset}, #{pageSize}")
    List<DesignerCommissionBill> findByDesignerId(@Param("designerId") Long designerId, @Param("offset") int offset, @Param("pageSize") int pageSize);

    @Select("SELECT COUNT(*) FROM designer_commission_bills WHERE designer_id=#{designerId}")
    long countByDesignerId(Long designerId);

    @Select("SELECT * FROM designer_commission_bills WHERE status=#{status} ORDER BY month DESC LIMIT #{offset}, #{pageSize}")
    List<DesignerCommissionBill> findByStatus(@Param("status") String status, @Param("offset") int offset, @Param("pageSize") int pageSize);

    @Select("SELECT COUNT(*) FROM designer_commission_bills WHERE status=#{status}")
    long countByStatus(String status);

    @Select("SELECT * FROM designer_commission_bills ORDER BY created_at DESC LIMIT #{offset}, #{pageSize}")
    List<DesignerCommissionBill> findAll(@Param("offset") int offset, @Param("pageSize") int pageSize);

    @Select("SELECT COUNT(*) FROM designer_commission_bills")
    long countAll();

    @Update("UPDATE designer_commission_bills SET status='settled', settled_at=CURRENT_TIMESTAMP WHERE id=#{id}")
    int settle(Long id);

    @Select("SELECT * FROM designer_commission_bills WHERE id=#{id}")
    DesignerCommissionBill findById(Long id);
}
