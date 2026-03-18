package com.yoyo.studyroom.service;

import com.yoyo.studyroom.dto.CourseDTO;
import com.yoyo.studyroom.entity.Course;

import java.util.List;
import java.util.Map;

public interface CourseService {

    /**
     * 获取用户所有课程
     */
    List<Course> getUserCourses(Long userId);

    /**
     * 获取用户某天的课程
     */
    List<Course> getUserCoursesByDay(Long userId, Integer dayOfWeek);

    /**
     * 添加课程
     */
    Course addCourse(Long userId, CourseDTO courseDTO);

    /**
     * 更新课程
     */
    void updateCourse(Long userId, Long courseId, CourseDTO courseDTO);

    /**
     * 删除课程
     */
    void deleteCourse(Long userId, Long courseId);

    /**
     * 批量导入课程
     */
    int importCourses(Long userId, List<CourseDTO> courses);

    /**
     * 获取用户空闲时间段
     */
    Map<Integer, List<int[]>> getFreeTime(Long userId, Integer week);
}
