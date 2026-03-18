package com.yoyo.studyroom.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yoyo.studyroom.entity.Course;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CourseMapper extends BaseMapper<Course> {

    /**
     * 查询用户某天的课程
     */
    List<Course> selectByUserIdAndDay(@Param("userId") Long userId, @Param("dayOfWeek") Integer dayOfWeek);
}
