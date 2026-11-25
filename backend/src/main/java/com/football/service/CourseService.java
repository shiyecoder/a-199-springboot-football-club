package com.football.service;

import com.football.common.PageResult;
import com.football.entity.Course;
import com.football.mapper.CourseMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;

@Service
public class CourseService {

    @Autowired
    private CourseMapper courseMapper;

    public PageResult<Course> findPage(int pageNum, int pageSize, String name, Long coachId, String category, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<Course> list = courseMapper.findList(name, coachId, category, status);
        PageInfo<Course> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), list);
    }

    public Course findById(Long id) { return courseMapper.findById(id); }
    public int add(Course course) { return courseMapper.insert(course); }
    public int update(Course course) { return courseMapper.update(course); }
    public int delete(Long id) { return courseMapper.deleteById(id); }
    public int countTotal() { return courseMapper.countTotal(); }
    public List<Map<String, Object>> countByCategory() { return courseMapper.countByCategory(); }
}
