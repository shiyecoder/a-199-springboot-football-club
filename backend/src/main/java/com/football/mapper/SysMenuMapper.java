package com.football.mapper;

import com.football.entity.SysMenu;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 系统菜单Mapper接口
 */
public interface SysMenuMapper {
    List<SysMenu> findAll();
    List<SysMenu> findByRoleId(@Param("roleId") Long roleId);
    SysMenu findById(@Param("id") Long id);
    int insert(SysMenu menu);
    int update(SysMenu menu);
    int deleteById(@Param("id") Long id);
    /** 查询角色关联的菜单ID */
    List<Long> findMenuIdsByRoleId(@Param("roleId") Long roleId);
    /** 删除角色的菜单关联 */
    int deleteRoleMenuByRoleId(@Param("roleId") Long roleId);
    /** 批量插入角色菜单关联 */
    int insertRoleMenu(@Param("roleId") Long roleId, @Param("menuIds") List<Long> menuIds);
}
