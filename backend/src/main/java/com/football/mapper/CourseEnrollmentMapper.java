package com.football.mapper;

import com.football.entity.CourseEnrollment;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface CourseEnrollmentMapper {
    List<CourseEnrollment> findList(@Param("courseId") Long courseId, @Param("userId") Long userId);
    CourseEnrollment findById(@Param("id") Long id);
    CourseEnrollment findByCourseAndUser(@Param("courseId") Long courseId, @Param("userId") Long userId);
    int insert(CourseEnrollment enrollment);
    int updateStatus(@Param("id") Long id, @Param("status") int status);
    int deleteById(@Param("id") Long id);
}
