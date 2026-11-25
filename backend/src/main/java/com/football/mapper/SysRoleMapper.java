package com.football.mapper;

import com.football.entity.SysRole;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 系统角色Mapper接口
 */
public interface SysRoleMapper {
    List<SysRole> findAll();
    List<SysRole> findList(@Param("roleName") String roleName);
    SysRole findById(@Param("id") Long id);
    int insert(SysRole role);
    int update(SysRole role);
    int deleteById(@Param("id") Long id);
}
