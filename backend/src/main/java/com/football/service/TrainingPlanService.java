package com.football.service;

import com.football.common.PageResult;
import com.football.entity.TrainingPlan;
import com.football.mapper.TrainingPlanMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;

/**
 * 训练计划服务类
 */
@Service
public class TrainingPlanService {

    @Autowired
    private TrainingPlanMapper planMapper;

    public PageResult<TrainingPlan> findPage(int pageNum, int pageSize, String title, Long coachId, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<TrainingPlan> list = planMapper.findList(title, coachId, status);
        PageInfo<TrainingPlan> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), list);
    }

    public TrainingPlan findById(Long id) { return planMapper.findById(id); }
    public int add(TrainingPlan plan) { return planMapper.insert(plan); }
    public int update(TrainingPlan plan) { return planMapper.update(plan); }
    public int delete(Long id) { return planMapper.deleteById(id); }
    public int countTotal() { return planMapper.countTotal(); }
    public List<Map<String, Object>> countByType() { return planMapper.countByType(); }
    public List<Map<String, Object>> countByMonth() { return planMapper.countByMonth(); }
}
