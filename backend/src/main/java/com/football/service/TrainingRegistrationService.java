package com.football.service;

import com.football.common.PageResult;
import com.football.entity.TrainingPlan;
import com.football.entity.TrainingRegistration;
import com.football.mapper.TrainingPlanMapper;
import com.football.mapper.TrainingRegistrationMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * 训练报名服务类
 */
@Service
public class TrainingRegistrationService {

    @Autowired
    private TrainingRegistrationMapper regMapper;
    @Autowired
    private TrainingPlanMapper planMapper;

    public PageResult<TrainingRegistration> findPage(int pageNum, int pageSize, Long trainingId, Long userId) {
        PageHelper.startPage(pageNum, pageSize);
        List<TrainingRegistration> list = regMapper.findList(trainingId, userId);
        PageInfo<TrainingRegistration> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), list);
    }

    /** 报名训练 */
    @Transactional
    public String register(Long trainingId, Long userId) {
        TrainingPlan plan = planMapper.findById(trainingId);
        if (plan == null) return "训练计划不存在";
        if (plan.getCurrentPlayers() >= plan.getMaxPlayers()) return "报名人数已满";
        TrainingRegistration exist = regMapper.findByTrainingAndUser(trainingId, userId);
        if (exist != null) {
            if (exist.getStatus() == 2) {
                regMapper.updateStatus(exist.getId(), 0);
                planMapper.updateCurrentPlayers(trainingId, 1);
                return null;
            }
            return "您已报名过此训练";
        }
        TrainingRegistration reg = new TrainingRegistration();
        reg.setTrainingId(trainingId);
        reg.setUserId(userId);
        reg.setStatus(0);
        regMapper.insert(reg);
        planMapper.updateCurrentPlayers(trainingId, 1);
        return null;
    }

    /** 取消报名（同时回退训练计划的当前报名人数） */
    @Transactional
    public void cancel(Long id) {
        TrainingRegistration reg = regMapper.findById(id);
        regMapper.updateStatus(id, 2);
        if (reg != null && reg.getStatus() == 0) {
            planMapper.updateCurrentPlayers(reg.getTrainingId(), -1);
        }
    }
}
