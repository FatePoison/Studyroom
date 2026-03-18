package com.yoyo.studyroom.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yoyo.studyroom.dto.*;
import com.yoyo.studyroom.entity.User;
import com.yoyo.studyroom.entity.UserPreference;
import com.yoyo.studyroom.exception.BusinessException;
import com.yoyo.studyroom.mapper.UserMapper;
import com.yoyo.studyroom.mapper.UserPreferenceMapper;
import com.yoyo.studyroom.service.UserService;
import com.yoyo.studyroom.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final UserPreferenceMapper userPreferenceMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Override
    @Transactional
    public LoginResponse register(RegisterRequest request) {
        // 检查用户名是否已存在
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, request.getUsername());
        if (userMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("用户名已存在");
        }

        // 创建用户
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRealName(request.getRealName());
        user.setStudentId(request.getStudentId());
        user.setEmail(request.getEmail());
        user.setCampus(request.getCampus());
        userMapper.insert(user);

        // 创建默认偏好
        UserPreference preference = new UserPreference();
        preference.setUserId(user.getId());
        preference.setPreferQuiet(true);
        preference.setPreferAc(false);
        preference.setPreferPower(true);
        preference.setMaxDistance(1000);
        userPreferenceMapper.insert(preference);

        // 生成Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        return new LoginResponse(token, user.getId(), user.getUsername(), user.getRealName(), user.getAvatar());
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        // 查找用户
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, request.getUsername());
        User user = userMapper.selectOne(wrapper);

        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        // 生成Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        return new LoginResponse(token, user.getId(), user.getUsername(), user.getRealName(), user.getAvatar());
    }

    @Override
    public UserProfileDTO getProfile(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        UserProfileDTO dto = new UserProfileDTO();
        BeanUtils.copyProperties(user, dto);
        return dto;
    }

    @Override
    public void updateProfile(Long userId, UserProfileDTO profileDTO) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (profileDTO.getRealName() != null) user.setRealName(profileDTO.getRealName());
        if (profileDTO.getStudentId() != null) user.setStudentId(profileDTO.getStudentId());
        if (profileDTO.getEmail() != null) user.setEmail(profileDTO.getEmail());
        if (profileDTO.getCampus() != null) user.setCampus(profileDTO.getCampus());
        if (profileDTO.getAvatar() != null) user.setAvatar(profileDTO.getAvatar());
        userMapper.updateById(user);
    }

    @Override
    public UserPreferenceDTO getPreference(Long userId) {
        LambdaQueryWrapper<UserPreference> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserPreference::getUserId, userId);
        UserPreference preference = userPreferenceMapper.selectOne(wrapper);

        if (preference == null) {
            // 返回默认偏好
            UserPreferenceDTO dto = new UserPreferenceDTO();
            dto.setPreferQuiet(true);
            dto.setPreferAc(false);
            dto.setPreferPower(true);
            dto.setMaxDistance(1000);
            return dto;
        }

        UserPreferenceDTO dto = new UserPreferenceDTO();
        BeanUtils.copyProperties(preference, dto);
        return dto;
    }

    @Override
    public void updatePreference(Long userId, UserPreferenceDTO preferenceDTO) {
        LambdaQueryWrapper<UserPreference> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserPreference::getUserId, userId);
        UserPreference preference = userPreferenceMapper.selectOne(wrapper);

        if (preference == null) {
            preference = new UserPreference();
            preference.setUserId(userId);
            BeanUtils.copyProperties(preferenceDTO, preference);
            userPreferenceMapper.insert(preference);
        } else {
            if (preferenceDTO.getPreferQuiet() != null) preference.setPreferQuiet(preferenceDTO.getPreferQuiet());
            if (preferenceDTO.getPreferAc() != null) preference.setPreferAc(preferenceDTO.getPreferAc());
            if (preferenceDTO.getPreferPower() != null) preference.setPreferPower(preferenceDTO.getPreferPower());
            if (preferenceDTO.getMaxDistance() != null) preference.setMaxDistance(preferenceDTO.getMaxDistance());
            userPreferenceMapper.updateById(preference);
        }
    }
}
