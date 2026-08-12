package com.example.decoration.mapper;

import com.example.decoration.entity.Issue;

import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface IssueMapper {

    @Insert("INSERT INTO issues (order_id, client_id, content, status) VALUES (#{orderId}, #{clientId}, #{content}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Issue issue);

    @Select("SELECT * FROM issues WHERE id=#{id}")
    Issue findById(Long id);

    @Select("SELECT * FROM issues WHERE order_id=#{orderId} ORDER BY created_at DESC")
    List<Issue> findByOrderId(Long orderId);

    @Update("UPDATE issues SET status=#{status}, reply=#{reply}, updated_at=CURRENT_TIMESTAMP WHERE id=#{id}")
    int updateReply(@Param("id") Long id, @Param("status") String status, @Param("reply") String reply);
}
