package com.example.decoration.mapper;

import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface FavoriteMapper {

    @Insert("INSERT INTO favorites (user_id, work_id) VALUES (#{userId}, #{workId})")
    int insert(@Param("userId") Long userId, @Param("workId") Long workId);

    @Delete("DELETE FROM favorites WHERE user_id=#{userId} AND work_id=#{workId}")
    int delete(@Param("userId") Long userId, @Param("workId") Long workId);

    @Select("SELECT COUNT(*) FROM favorites WHERE user_id=#{userId} AND work_id=#{workId}")
    int exists(@Param("userId") Long userId, @Param("workId") Long workId);

    @Select("SELECT work_id FROM favorites WHERE user_id=#{userId}")
    List<Long> findWorkIdsByUserId(Long userId);

    @Select("SELECT work_id FROM favorites WHERE user_id=#{userId} ORDER BY created_at DESC LIMIT #{offset}, #{pageSize}")
    List<Long> findWorkIdsByUserIdPaged(@Param("userId") Long userId, @Param("offset") int offset, @Param("pageSize") int pageSize);

    @Select("SELECT COUNT(*) FROM favorites WHERE user_id=#{userId}")
    long countByUserId(Long userId);
}
