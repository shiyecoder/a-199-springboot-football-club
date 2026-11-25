package com.football.service;

import com.football.common.PageResult;
import com.football.entity.MatchSchedule;
import com.football.mapper.MatchScheduleMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;

@Service
public class MatchScheduleService {

    @Autowired
    private MatchScheduleMapper matchMapper;

    public PageResult<MatchSchedule> findPage(int pageNum, int pageSize, String title, String matchType, Long coachId, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<MatchSchedule> list = matchMapper.findList(title, matchType, coachId, status);
        PageInfo<MatchSchedule> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), list);
    }

    public MatchSchedule findById(Long id) { return matchMapper.findById(id); }
    public int add(MatchSchedule match) { return matchMapper.insert(match); }
    public int update(MatchSchedule match) { return matchMapper.update(match); }
    public int delete(Long id) { return matchMapper.deleteById(id); }
    public int countTotal() { return matchMapper.countTotal(); }
    public List<Map<String, Object>> countByType() { return matchMapper.countByType(); }
    public List<Map<String, Object>> countByMonth() { return matchMapper.countByMonth(); }
}
