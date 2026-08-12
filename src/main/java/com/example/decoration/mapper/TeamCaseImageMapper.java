package com.example.decoration.mapper;

import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface TeamCaseImageMapper {

    @Insert("INSERT INTO team_case_images (case_id, url, sort_order) VALUES (#{caseId}, #{url}, #{sortOrder})")
    int insert(@Param("caseId") Long caseId, @Param("url") String url, @Param("sortOrder") int sortOrder);

    @Select("SELECT url FROM team_case_images WHERE case_id=#{caseId} ORDER BY sort_order")
    List<String> findByCaseId(Long caseId);

    @Delete("DELETE FROM team_case_images WHERE case_id=#{caseId}")
    int deleteByCaseId(Long caseId);
}
