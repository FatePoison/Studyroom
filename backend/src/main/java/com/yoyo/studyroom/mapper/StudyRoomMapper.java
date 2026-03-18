package com.yoyo.studyroom.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yoyo.studyroom.entity.StudyRoom;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface StudyRoomMapper extends BaseMapper<StudyRoom> {

    /**
     * 查询指定时段空闲的教室
     */
    List<StudyRoom> selectAvailableRooms(@Param("dayOfWeek") Integer dayOfWeek,
                                          @Param("section") Integer section,
                                          @Param("week") Integer week,
                                          @Param("campus") String campus);
}
