package com.yoyo.studyroom.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class StudyStatsVO {

    private Integer totalMinutes;           // 总学习时长(分钟)

    private Integer totalDays;              // 总学习天数

    private Integer totalSessions;          // 总签到次数

    private Double avgMinutesPerDay;        // 日均学习时长

    private List<Map<String, Object>> dailyStats;    // 每日学习时长

    private List<Map<String, Object>> roomStats;     // 各教室使用统计
}
