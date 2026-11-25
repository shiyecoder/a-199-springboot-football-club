package com.football.service;

import com.football.common.PageResult;
import com.football.entity.SysRole;
import com.football.mapper.SysRoleMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * 系统角色服务类
 */
@Service
public class SysRoleService {

    @Autowired
    private SysRoleMapper roleMapper;

    public List<SysRole> findAll() { return roleMapper.findAll(); }

    public PageResult<SysRole> findPage(int pageNum, int pageSize, String roleName) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysRole> list = roleMapper.findList(roleName);
        PageInfo<SysRole> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), list);
    }

    public SysRole findById(Long id) { return roleMapper.findById(id); }
    public int add(SysRole role) { return roleMapper.insert(role); }
    public int update(SysRole role) { return roleMapper.update(role); }
    public int delete(Long id) { return roleMapper.deleteById(id); }
}
