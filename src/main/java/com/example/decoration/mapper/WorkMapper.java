package com.example.decoration.mapper;

import com.example.decoration.entity.Work;

import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface WorkMapper {

    @Insert("INSERT INTO works (designer_id, title, cover, style, house_type, area, description, status, review_status) VALUES (#{designerId}, #{title}, #{cover}, #{style}, #{houseType}, #{area}, #{description}, #{status}, #{reviewStatus})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Work work);

    @Update("UPDATE works SET title=#{title}, cover=#{cover}, style=#{style}, house_type=#{houseType}, area=#{area}, description=#{description}, status=#{status}, updated_at=CURRENT_TIMESTAMP WHERE id=#{id}")
    int update(Work work);

    @Delete("DELETE FROM works WHERE id=#{id}")
    int deleteById(Long id);

    @Select("SELECT * FROM works WHERE id=#{id}")
    Work findById(Long id);

    @Select("SELECT * FROM works WHERE designer_id=#{designerId} ORDER BY created_at DESC LIMIT #{offset}, #{pageSize}")
    List<Work> findByDesignerId(@Param("designerId") Long designerId, @Param("offset") int offset, @Param("pageSize") int pageSize);

    @Select("SELECT COUNT(*) FROM works WHERE designer_id=#{designerId}")
    long countByDesignerId(Long designerId);

    List<Work> findByCondition(@Param("style") String style, @Param("houseType") String houseType, @Param("areaMin") Double areaMin, @Param("areaMax") Double areaMax, @Param("status") String status, @Param("offset") int offset, @Param("pageSize") int pageSize);

    long countByCondition(@Param("style") String style, @Param("houseType") String houseType, @Param("areaMin") Double areaMin, @Param("areaMax") Double areaMax, @Param("status") String status);

    @Update("UPDATE works SET review_status=#{reviewStatus}, reject_reason=#{rejectReason}, updated_at=CURRENT_TIMESTAMP WHERE id=#{id}")
    int updateReviewStatus(@Param("id") Long id, @Param("reviewStatus") String reviewStatus, @Param("rejectReason") String rejectReason);

    @Update("UPDATE works SET is_takedown=1, takedown_reason=#{reason}, updated_at=CURRENT_TIMESTAMP WHERE id=#{id}")
    int takedown(@Param("id") Long id, @Param("reason") String reason);

    @Select("SELECT COUNT(*) FROM works WHERE review_status='pending'")
    long countPendingReview();

    @Select("SELECT COUNT(*) FROM works WHERE designer_id=#{designerId} AND status='published' AND review_status='pass'")
    long countPublishedByDesignerId(Long designerId);
}
