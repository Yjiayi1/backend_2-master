package com.example.decoration.mapper;

import com.example.decoration.entity.PlanComment;

import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface PlanCommentMapper {

    @Insert("INSERT INTO plan_comments (plan_version_id, client_id, content) VALUES (#{planVersionId}, #{clientId}, #{content})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(PlanComment comment);

    @Select("SELECT pc.*, u.nickname as client_name FROM plan_comments pc LEFT JOIN users u ON pc.client_id=u.id WHERE pc.plan_version_id=#{planVersionId} ORDER BY pc.created_at ASC")
    List<PlanComment> findByVersionId(Long planVersionId);
}
