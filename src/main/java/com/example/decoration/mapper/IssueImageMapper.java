package com.example.decoration.mapper;

import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface IssueImageMapper {

    @Insert("INSERT INTO issue_images (issue_id, url) VALUES (#{issueId}, #{url})")
    int insert(@Param("issueId") Long issueId, @Param("url") String url);

    @Select("SELECT url FROM issue_images WHERE issue_id=#{issueId}")
    List<String> findByIssueId(Long issueId);
}
