package com.yoyo.studyroom.service;

import com.yoyo.studyroom.dto.StudyStatsVO;
import com.yoyo.studyroom.entity.CheckIn;

public interface CheckInService {

    /**
     * 签到
     */
    CheckIn checkIn(Long userId, Long roomId);

    /**
     * 签退
     */
    CheckIn checkOut(Long userId);

    /**
     * 获取当前签到状态
     */
    CheckIn getCurrentCheckIn(Long userId);

    /**
     * 获取学习统计
     */
    StudyStatsVO getStudyStats(Long userId, Integer days);
}
