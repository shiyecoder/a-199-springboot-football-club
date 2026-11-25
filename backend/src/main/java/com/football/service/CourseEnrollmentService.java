package com.football.service;

import com.football.common.PageResult;
import com.football.entity.Course;
import com.football.entity.CourseEnrollment;
import com.football.mapper.CourseEnrollmentMapper;
import com.football.mapper.CourseMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class CourseEnrollmentService {

    @Autowired
    private CourseEnrollmentMapper enrollMapper;
    @Autowired
    private CourseMapper courseMapper;

    public PageResult<CourseEnrollment> findPage(int pageNum, int pageSize, Long courseId, Long userId) {
        PageHelper.startPage(pageNum, pageSize);
        List<CourseEnrollment> list = enrollMapper.findList(courseId, userId);
        PageInfo<CourseEnrollment> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), list);
    }

    @Transactional
    public String enroll(Long courseId, Long userId) {
        Course course = courseMapper.findById(courseId);
        if (course == null) return "课程不存在";
        if (course.getStatus() == 0) return "该课程已停课";
        if (course.getCurrentStudents() >= course.getMaxStudents()) return "该课程已满员";
        CourseEnrollment exist = enrollMapper.findByCourseAndUser(courseId, userId);
        if (exist != null) {
            if (exist.getStatus() == 2) {
                enrollMapper.updateStatus(exist.getId(), 0);
                courseMapper.updateCurrentStudents(courseId, 1);
                return null;
            }
            return "您已选过此课程";
        }
        CourseEnrollment enrollment = new CourseEnrollment();
        enrollment.setCourseId(courseId);
        enrollment.setUserId(userId);
        enrollment.setStatus(0);
        enrollMapper.insert(enrollment);
        courseMapper.updateCurrentStudents(courseId, 1);
        return null;
    }

    @Transactional
    public void drop(Long id) {
        CourseEnrollment enrollment = enrollMapper.findById(id);
        enrollMapper.updateStatus(id, 2);
        if (enrollment != null && enrollment.getStatus() != 2) {
            courseMapper.updateCurrentStudents(enrollment.getCourseId(), -1);
        }
    }
}
