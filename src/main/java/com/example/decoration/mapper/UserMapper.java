package com.example.decoration.mapper;

import com.example.decoration.entity.User;

import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface UserMapper {

    @Select("SELECT * FROM users WHERE phone = #{phone}")
    User findByPhone(String phone);

    @Select("SELECT * FROM users WHERE id = #{id}")
    User findById(Long id);

    @Insert("INSERT INTO users (phone, password_hash, role, nickname, status) VALUES (#{phone}, #{passwordHash}, #{role}, #{nickname}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);

    @Update("UPDATE users SET nickname=#{nickname}, avatar=#{avatar}, gender=#{gender}, region=#{region}, updated_at=CURRENT_TIMESTAMP WHERE id=#{id}")
    int updateProfile(User user);

    @Update("UPDATE users SET password_hash=#{passwordHash}, updated_at=CURRENT_TIMESTAMP WHERE id=#{id}")
    int updatePassword(@Param("id") Long id, @Param("passwordHash") String passwordHash);

    @Update("UPDATE users SET status=#{status}, updated_at=CURRENT_TIMESTAMP WHERE id=#{id}")
    int updateStatus(@Param("id") Long id, @Param("status") String status);

    @Select("SELECT * FROM users WHERE role = 'designer' ORDER BY created_at DESC LIMIT #{offset}, #{pageSize}")
    List<User> findDesigners(@Param("offset") int offset, @Param("pageSize") int pageSize);

    @Select("SELECT COUNT(*) FROM users WHERE role = 'designer'")
    long countDesigners();

    @Select("SELECT * FROM users WHERE role = #{role} ORDER BY created_at DESC LIMIT #{offset}, #{pageSize}")
    List<User> findByRole(@Param("role") String role, @Param("offset") int offset, @Param("pageSize") int pageSize);

    @Select("SELECT COUNT(*) FROM users WHERE role = #{role}")
    long countByRole(String role);
}
