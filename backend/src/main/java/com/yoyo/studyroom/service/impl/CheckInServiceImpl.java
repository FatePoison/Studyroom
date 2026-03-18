package com.yoyo.studyroom.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yoyo.studyroom.dto.StudyStatsVO;
import com.yoyo.studyroom.entity.CheckIn;
import com.yoyo.studyroom.exception.BusinessException;
import com.yoyo.studyroom.mapper.CheckInMapper;
import com.yoyo.studyroom.service.CheckInService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CheckInServiceImpl implements CheckInService {

    private final CheckInMapper checkInMapper;

    @Override
    public CheckIn checkIn(Long userId, Long roomId) {
        // 检查是否已有未签退的记录
        CheckIn current = getCurrentCheckIn(userId);
        if (current != null) {
            throw new BusinessException("您已在「" + current.getRoomId() + "」签到，请先签退");
        }

        CheckIn checkIn = new CheckIn();
        checkIn.setUserId(userId);
        checkIn.setRoomId(roomId);
        checkIn.setCheckInTime(LocalDateTime.now());
        checkInMapper.insert(checkIn);
        return checkIn;
    }

    @Override
    public CheckIn checkOut(Long userId) {
        CheckIn current = getCurrentCheckIn(userId);
        if (current == null) {
            throw new BusinessException("您当前没有签到记录");
        }

        current.setCheckOutTime(LocalDateTime.now());
        // 计算学习时长(分钟)
        long minutes = Duration.between(current.getCheckInTime(), current.getCheckOutTime()).toMinutes();
        current.setDuration((int) minutes);
        checkInMapper.updateById(current);
        return current;
    }

    @Override
    public CheckIn getCurrentCheckIn(Long userId) {
        LambdaQueryWrapper<CheckIn> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CheckIn::getUserId, userId)
               .isNull(CheckIn::getCheckOutTime)
               .orderByDesc(CheckIn::getCheckInTime)
               .last("LIMIT 1");
        return checkInMapper.selectOne(wrapper);
    }

    @Override
    public StudyStatsVO getStudyStats(Long userId, Integer days) {
        if (days == null || days <= 0) days = 30;

        StudyStatsVO stats = new StudyStatsVO();

        // 每日学习时长
        List<Map<String, Object>> dailyStats = checkInMapper.selectDailyStats(userId, days);
        stats.setDailyStats(dailyStats);

        // 各教室使用统计
        List<Map<String, Object>> roomStats = checkInMapper.selectRoomStats(userId);
        stats.setRoomStats(roomStats);

        // 汇总统计
        int totalMinutes = 0;
        int totalSessions = 0;
        for (Map<String, Object> daily : dailyStats) {
            Object minutesObj = daily.get("total_minutes");
            Object sessionsObj = daily.get("session_count");
            totalMinutes += minutesObj != null ? ((Number) minutesObj).intValue() : 0;
            totalSessions += sessionsObj != null ? ((Number) sessionsObj).intValue() : 0;
        }

        stats.setTotalMinutes(totalMinutes);
        stats.setTotalDays(dailyStats.size());
        stats.setTotalSessions(totalSessions);
        stats.setAvgMinutesPerDay(dailyStats.isEmpty() ? 0.0 : (double) totalMinutes / dailyStats.size());

        return stats;
    }
}
