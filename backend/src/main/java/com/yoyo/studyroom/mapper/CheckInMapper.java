package com.yoyo.studyroom.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yoyo.studyroom.entity.CheckIn;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface CheckInMapper extends BaseMapper<CheckIn> {

    /**
     * 查询用户每日学习时长统计
     */
    List<Map<String, Object>> selectDailyStats(@Param("userId") Long userId,
                                                @Param("days") Integer days);

    /**
     * 查询用户各教室使用统计
     */
    List<Map<String, Object>> selectRoomStats(@Param("userId") Long userId);

    /**
     * 查询教室使用率统计
     */
    List<Map<String, Object>> selectRoomUsageStats();
}
