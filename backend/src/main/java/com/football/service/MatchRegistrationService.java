package com.football.service;

import com.football.common.PageResult;
import com.football.entity.MatchRegistration;
import com.football.mapper.MatchRegistrationMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class MatchRegistrationService {

    @Autowired
    private MatchRegistrationMapper mapper;

    public PageResult<MatchRegistration> findPage(int pageNum, int pageSize, Long matchId, Long userId) {
        PageHelper.startPage(pageNum, pageSize);
        List<MatchRegistration> list = mapper.findList(matchId, userId);
        PageInfo<MatchRegistration> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), list);
    }

    public List<MatchRegistration> findList(Long matchId, Long userId) {
        return mapper.findList(matchId, userId);
    }

    public String register(Long matchId, Long userId) {
        MatchRegistration existing = mapper.findByMatchAndUser(matchId, userId);
        if (existing != null) {
            if (existing.getStatus() == 2) {
                mapper.updateStatus(existing.getId(), 0);
                return null;
            }
            return "您已报名该赛事";
        }
        MatchRegistration reg = new MatchRegistration();
        reg.setMatchId(matchId);
        reg.setUserId(userId);
        reg.setStatus(0);
        mapper.insert(reg);
        return null;
    }

    public int updateStatus(Long id, Integer status) {
        return mapper.updateStatus(id, status);
    }

    public int cancel(Long id) {
        return mapper.updateStatus(id, 2);
    }

    public int countByMatch(Long matchId) {
        return mapper.countByMatch(matchId);
    }

    @Transactional
    public void batchRegister(Long matchId, List<Long> userIds) {
        mapper.deleteByMatch(matchId);
        for (Long userId : userIds) {
            MatchRegistration reg = new MatchRegistration();
            reg.setMatchId(matchId);
            reg.setUserId(userId);
            reg.setStatus(1);
            mapper.insert(reg);
        }
    }
}
