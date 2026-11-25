package com.football.service;

import com.football.common.PageResult;
import com.football.entity.Coach;
import com.football.mapper.CoachMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * 教练服务类
 */
@Service
public class CoachService {

    @Autowired
    private CoachMapper coachMapper;

    public PageResult<Coach> findPage(int pageNum, int pageSize, String name, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<Coach> list = coachMapper.findList(name, status);
        PageInfo<Coach> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), list);
    }

    public List<Coach> findAll() { return coachMapper.findAll(); }
    public Coach findById(Long id) { return coachMapper.findById(id); }
    public int add(Coach coach) { return coachMapper.insert(coach); }
    public int update(Coach coach) { return coachMapper.update(coach); }
    public int delete(Long id) { return coachMapper.deleteById(id); }
    public int countTotal() { return coachMapper.countTotal(); }
}
