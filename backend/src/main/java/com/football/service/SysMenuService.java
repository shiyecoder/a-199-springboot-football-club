package com.football.service;

import com.football.entity.SysMenu;
import com.football.mapper.SysMenuMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 系统菜单服务类
 * 负责菜单的CRUD以及角色菜单分配
 */
@Service
public class SysMenuService {

    @Autowired
    private SysMenuMapper menuMapper;

    /** 获取所有菜单（树形结构） */
    public List<SysMenu> findAllTree() {
        List<SysMenu> all = menuMapper.findAll();
        return buildTree(all, 0L);
    }

    /** 获取所有菜单（平铺） */
    public List<SysMenu> findAll() { return menuMapper.findAll(); }

    /** 根据角色获取菜单树 */
    public List<SysMenu> findTreeByRoleId(Long roleId) {
        List<SysMenu> menus = menuMapper.findByRoleId(roleId);
        return buildTree(menus, 0L);
    }

    /** 构建菜单树 */
    private List<SysMenu> buildTree(List<SysMenu> menus, Long parentId) {
        return menus.stream()
                .filter(m -> parentId.equals(m.getParentId()))
                .peek(m -> m.setChildren(buildTree(menus, m.getId())))
                .collect(Collectors.toList());
    }

    public SysMenu findById(Long id) { return menuMapper.findById(id); }
    public int add(SysMenu menu) { return menuMapper.insert(menu); }
    public int update(SysMenu menu) { return menuMapper.update(menu); }
    public int delete(Long id) { return menuMapper.deleteById(id); }

    /** 获取角色已分配的菜单ID */
    public List<Long> findMenuIdsByRoleId(Long roleId) { return menuMapper.findMenuIdsByRoleId(roleId); }

    /** 为角色分配菜单 */
    public void assignMenus(Long roleId, List<Long> menuIds) {
        menuMapper.deleteRoleMenuByRoleId(roleId);
        if (menuIds != null && !menuIds.isEmpty()) {
            menuMapper.insertRoleMenu(roleId, menuIds);
        }
    }
}
