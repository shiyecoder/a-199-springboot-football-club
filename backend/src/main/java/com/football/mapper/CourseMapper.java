package com.football.mapper;

import com.football.entity.Course;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

public interface CourseMapper {
    List<Course> findList(@Param("name") String name, @Param("coachId") Long coachId,
                          @Param("category") String category, @Param("status") Integer status);
    Course findById(@Param("id") Long id);
    int insert(Course course);
    int update(Course course);
    int deleteById(@Param("id") Long id);
    int updateCurrentStudents(@Param("id") Long id, @Param("delta") int delta);
    int countTotal();
    List<Map<String, Object>> countByCategory();
}
