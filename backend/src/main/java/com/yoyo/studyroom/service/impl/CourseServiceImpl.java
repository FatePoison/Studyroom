package com.yoyo.studyroom.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yoyo.studyroom.dto.CourseDTO;
import com.yoyo.studyroom.entity.Course;
import com.yoyo.studyroom.exception.BusinessException;
import com.yoyo.studyroom.mapper.CourseMapper;
import com.yoyo.studyroom.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private final CourseMapper courseMapper;

    // 每天总共12节课
    private static final int TOTAL_SECTIONS = 12;

    @Override
    public List<Course> getUserCourses(Long userId) {
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Course::getUserId, userId)
               .orderByAsc(Course::getDayOfWeek)
               .orderByAsc(Course::getStartSection);
        return courseMapper.selectList(wrapper);
    }

    @Override
    public List<Course> getUserCoursesByDay(Long userId, Integer dayOfWeek) {
        return courseMapper.selectByUserIdAndDay(userId, dayOfWeek);
    }

    @Override
    public Course addCourse(Long userId, CourseDTO courseDTO) {
        // 检查时间冲突
        checkTimeConflict(userId, courseDTO, null);

        Course course = new Course();
        BeanUtils.copyProperties(courseDTO, course);
        course.setUserId(userId);

        // 自动分配颜色
        if (course.getColor() == null) {
            course.setColor(getRandomColor());
        }

        courseMapper.insert(course);
        return course;
    }

    @Override
    public void updateCourse(Long userId, Long courseId, CourseDTO courseDTO) {
        Course course = courseMapper.selectById(courseId);
        if (course == null || !course.getUserId().equals(userId)) {
            throw new BusinessException("课程不存在");
        }

        // 检查时间冲突(排除自身)
        checkTimeConflict(userId, courseDTO, courseId);

        if (courseDTO.getCourseName() != null) course.setCourseName(courseDTO.getCourseName());
        if (courseDTO.getTeacher() != null) course.setTeacher(courseDTO.getTeacher());
        if (courseDTO.getLocation() != null) course.setLocation(courseDTO.getLocation());
        if (courseDTO.getDayOfWeek() != null) course.setDayOfWeek(courseDTO.getDayOfWeek());
        if (courseDTO.getStartSection() != null) course.setStartSection(courseDTO.getStartSection());
        if (courseDTO.getEndSection() != null) course.setEndSection(courseDTO.getEndSection());
        if (courseDTO.getStartWeek() != null) course.setStartWeek(courseDTO.getStartWeek());
        if (courseDTO.getEndWeek() != null) course.setEndWeek(courseDTO.getEndWeek());
        if (courseDTO.getColor() != null) course.setColor(courseDTO.getColor());

        courseMapper.updateById(course);
    }

    @Override
    public void deleteCourse(Long userId, Long courseId) {
        Course course = courseMapper.selectById(courseId);
        if (course == null || !course.getUserId().equals(userId)) {
            throw new BusinessException("课程不存在");
        }
        courseMapper.deleteById(courseId);
    }

    @Override
    @Transactional
    public int importCourses(Long userId, List<CourseDTO> courses) {
        int count = 0;
        for (CourseDTO dto : courses) {
            Course course = new Course();
            BeanUtils.copyProperties(dto, course);
            course.setUserId(userId);
            if (course.getColor() == null) {
                course.setColor(getRandomColor());
            }
            courseMapper.insert(course);
            count++;
        }
        return count;
    }

    @Override
    public Map<Integer, List<int[]>> getFreeTime(Long userId, Integer week) {
        Map<Integer, List<int[]>> freeTimeMap = new HashMap<>();

        for (int day = 1; day <= 7; day++) {
            List<Course> courses = courseMapper.selectByUserIdAndDay(userId, day);

            // 过滤当前周的课程
            final int currentWeek = week;
            List<Course> weekCourses = courses.stream()
                    .filter(c -> c.getStartWeek() <= currentWeek && c.getEndWeek() >= currentWeek)
                    .toList();

            // 标记已占用的节次
            boolean[] occupied = new boolean[TOTAL_SECTIONS + 1];
            for (Course c : weekCourses) {
                for (int s = c.getStartSection(); s <= c.getEndSection(); s++) {
                    if (s <= TOTAL_SECTIONS) {
                        occupied[s] = true;
                    }
                }
            }

            // 找出空闲时间段
            List<int[]> freeSlots = new ArrayList<>();
            int start = -1;
            for (int s = 1; s <= TOTAL_SECTIONS; s++) {
                if (!occupied[s]) {
                    if (start == -1) start = s;
                } else {
                    if (start != -1) {
                        freeSlots.add(new int[]{start, s - 1});
                        start = -1;
                    }
                }
            }
            if (start != -1) {
                freeSlots.add(new int[]{start, TOTAL_SECTIONS});
            }

            freeTimeMap.put(day, freeSlots);
        }

        return freeTimeMap;
    }

    /**
     * 检查课程时间冲突
     */
    private void checkTimeConflict(Long userId, CourseDTO dto, Long excludeId) {
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Course::getUserId, userId)
               .eq(Course::getDayOfWeek, dto.getDayOfWeek());

        if (excludeId != null) {
            wrapper.ne(Course::getId, excludeId);
        }

        List<Course> existingCourses = courseMapper.selectList(wrapper);
        for (Course existing : existingCourses) {
            // 检查周次是否重叠
            int newStartWeek = dto.getStartWeek() != null ? dto.getStartWeek() : 1;
            int newEndWeek = dto.getEndWeek() != null ? dto.getEndWeek() : 18;
            boolean weekOverlap = newStartWeek <= existing.getEndWeek() && newEndWeek >= existing.getStartWeek();

            // 检查节次是否重叠
            boolean sectionOverlap = dto.getStartSection() <= existing.getEndSection()
                    && dto.getEndSection() >= existing.getStartSection();

            if (weekOverlap && sectionOverlap) {
                throw new BusinessException("课程时间与「" + existing.getCourseName() + "」冲突");
            }
        }
    }

    /**
     * 随机颜色
     */
    private String getRandomColor() {
        String[] colors = {"#409EFF", "#67C23A", "#E6A23C", "#F56C6C", "#909399",
                "#8B5CF6", "#EC4899", "#14B8A6", "#F97316", "#6366F1"};
        return colors[new Random().nextInt(colors.length)];
    }
}
