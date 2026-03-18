package com.yoyo.studyroom.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yoyo.studyroom.entity.RoomSchedule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RoomScheduleMapper extends BaseMapper<RoomSchedule> {

    /**
     * 查询某教室某天的排课
     */
    List<RoomSchedule> selectByRoomAndDay(@Param("roomId") Long roomId, @Param("dayOfWeek") Integer dayOfWeek);

    /**
     * 计算教室在某天的占用节次数
     */
    Integer countOccupiedSections(@Param("roomId") Long roomId,
                                  @Param("dayOfWeek") Integer dayOfWeek,
                                  @Param("week") Integer week);
}
