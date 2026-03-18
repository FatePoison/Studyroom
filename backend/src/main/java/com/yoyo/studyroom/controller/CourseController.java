package com.yoyo.studyroom.controller;

import com.yoyo.studyroom.dto.CourseDTO;
import com.yoyo.studyroom.entity.Course;
import com.yoyo.studyroom.service.CourseService;
import com.yoyo.studyroom.util.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;

    /**
     * 获取用户所有课程
     */
    @GetMapping
    public Result<List<Course>> getUserCourses(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success(courseService.getUserCourses(userId));
    }

    /**
     * 获取某天的课程
     */
    @GetMapping("/day/{dayOfWeek}")
    public Result<List<Course>> getCoursesByDay(Authentication authentication,
                                                 @PathVariable Integer dayOfWeek) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success(courseService.getUserCoursesByDay(userId, dayOfWeek));
    }

    /**
     * 添加课程
     */
    @PostMapping
    public Result<Course> addCourse(Authentication authentication,
                                     @Valid @RequestBody CourseDTO courseDTO) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success("添加成功", courseService.addCourse(userId, courseDTO));
    }

    /**
     * 更新课程
     */
    @PutMapping("/{id}")
    public Result<Void> updateCourse(Authentication authentication,
                                      @PathVariable Long id,
                                      @Valid @RequestBody CourseDTO courseDTO) {
        Long userId = (Long) authentication.getPrincipal();
        courseService.updateCourse(userId, id, courseDTO);
        return Result.success("更新成功", null);
    }

    /**
     * 删除课程
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteCourse(Authentication authentication, @PathVariable Long id) {
        Long userId = (Long) authentication.getPrincipal();
        courseService.deleteCourse(userId, id);
        return Result.success("删除成功", null);
    }

    /**
     * 批量导入课程
     */
    @PostMapping("/import")
    public Result<Integer> importCourses(Authentication authentication,
                                          @RequestBody List<CourseDTO> courses) {
        Long userId = (Long) authentication.getPrincipal();
        int count = courseService.importCourses(userId, courses);
        return Result.success("成功导入" + count + "门课程", count);
    }

    /**
     * 获取空闲时间
     */
    @GetMapping("/free-time")
    public Result<Map<Integer, List<int[]>>> getFreeTime(Authentication authentication,
                                                          @RequestParam(defaultValue = "1") Integer week) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success(courseService.getFreeTime(userId, week));
    }
}
