package com.example.decoration.service.impl;

import com.example.decoration.common.BusinessException;
import com.example.decoration.common.ErrorCode;
import com.example.decoration.entity.DesignerProfile;
import com.example.decoration.entity.TeamProfile;
import com.example.decoration.entity.User;
import com.example.decoration.mapper.DesignerProfileMapper;
import com.example.decoration.mapper.TeamProfileMapper;
import com.example.decoration.mapper.UserMapper;
import com.example.decoration.service.UserService;
import com.example.decoration.util.JwtUtil;

import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final DesignerProfileMapper designerProfileMapper;
    private final TeamProfileMapper teamProfileMapper;
    private final JwtUtil jwtUtil;

    public UserServiceImpl(UserMapper userMapper, DesignerProfileMapper designerProfileMapper, TeamProfileMapper teamProfileMapper, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.designerProfileMapper = designerProfileMapper;
        this.teamProfileMapper = teamProfileMapper;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public Map<String, Object> register(String phone, String password, String code, String role) {
        User existing = userMapper.findByPhone(phone);
        if (existing != null) {
            throw new BusinessException(ErrorCode.CONFLICT, "该手机号已注册");
        }

        User user = new User();
        user.setPhone(phone);
        user.setPasswordHash(encryptPassword(password));
        user.setNickname("用户" + phone.substring(phone.length() - 4));
        user.setRole(role);
        user.setStatus("active");
        userMapper.insert(user);

        // 创建角色扩展信息
        if ("designer".equals(role)) {
            DesignerProfile profile = new DesignerProfile();
            profile.setUserId(user.getId());
            designerProfileMapper.insert(profile);
        } else if ("team".equals(role)) {
            TeamProfile profile = new TeamProfile();
            profile.setUserId(user.getId());
            profile.setCompanyName("待完善");
            teamProfileMapper.insert(profile);
        }

        String token = jwtUtil.generateToken(user.getId(), user.getRole());
        Map<String, Object> data = new HashMap<>();
        data.put("userId", user.getId());
        data.put("token", token);
        return data;
    }

    @Override
    public Map<String, Object> login(String phone, String password) {
        User user = userMapper.findByPhone(phone);
        if (user == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "手机号或密码错误");
        }
        if (!"active".equals(user.getStatus())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "账号已被禁用");
        }
        if (!encryptPassword(password).equals(user.getPasswordHash())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "手机号或密码错误");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getRole());
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("userId", user.getId());
        data.put("role", user.getRole());
        data.put("nickname", user.getNickname());
        return data;
    }

    @Override
    public void logout(Long userId) {
        // 后续接入Redis后在此使token失效
    }

    @Override
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "用户不存在");
        }
        if (!encryptPassword(oldPassword).equals(user.getPasswordHash())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "原密码错误");
        }
        userMapper.updatePassword(userId, encryptPassword(newPassword));
    }

    @Override
    public User getProfile(Long userId) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "用户不存在");
        }
        user.setPasswordHash(null);
        return user;
    }

    @Override
    public void updateProfile(User user) {
        userMapper.updateProfile(user);
    }

    private String encryptPassword(String password) {
        return DigestUtils.md5DigestAsHex(("decoration_salt_" + password).getBytes(StandardCharsets.UTF_8));
    }
}
