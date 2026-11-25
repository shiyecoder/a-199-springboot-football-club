package com.football.service;

import com.football.common.PageResult;
import com.football.entity.SysLog;
import com.football.mapper.SysLogMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class SysLogService {

    @Autowired
    private SysLogMapper sysLogMapper;

    public PageResult<SysLog> findPage(int pageNum, int pageSize, String username, String operation) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysLog> list = sysLogMapper.findList(username, operation);
        PageInfo<SysLog> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), list);
    }

    public void add(SysLog log) {
        sysLogMapper.insert(log);
    }

    public void deleteByIds(List<Long> ids) {
        sysLogMapper.deleteByIds(ids);
    }
}
