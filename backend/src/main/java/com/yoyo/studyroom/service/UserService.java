package com.yoyo.studyroom.service;

import com.yoyo.studyroom.dto.*;

public interface UserService {

    /**
     * 用户注册
     */
    LoginResponse register(RegisterRequest request);

    /**
     * 用户登录
     */
    LoginResponse login(LoginRequest request);

    /**
     * 获取用户信息
     */
    UserProfileDTO getProfile(Long userId);

    /**
     * 更新用户信息
     */
    void updateProfile(Long userId, UserProfileDTO profileDTO);

    /**
     * 获取用户偏好
     */
    UserPreferenceDTO getPreference(Long userId);

    /**
     * 更新用户偏好
     */
    void updatePreference(Long userId, UserPreferenceDTO preferenceDTO);
}
