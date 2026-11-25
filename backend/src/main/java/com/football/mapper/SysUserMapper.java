package com.football.mapper;

import com.football.entity.SysUser;
import org.apache.ibatis.annotations.Param;
import java.math.BigDecimal;
import java.util.List;

/**
 * 系统用户Mapper接口
 */
public interface SysUserMapper {
    /** 根据用户名查询用户 */
    SysUser findByUsername(@Param("username") String username);
    /** 根据ID查询用户 */
    SysUser findById(@Param("id") Long id);
    /** 条件查询用户列表 */
    List<SysUser> findList(@Param("username") String username, @Param("realName") String realName, @Param("roleId") Long roleId, @Param("status") Integer status, @Param("phone") String phone);
    /** 新增用户 */
    int insert(SysUser user);
    /** 更新用户 */
    int update(SysUser user);
    /** 删除用户 */
    int deleteById(@Param("id") Long id);
    /** 更新密码 */
    int updatePassword(@Param("id") Long id, @Param("password") String password);
    /** 更新头像 */
    int updateAvatar(@Param("id") Long id, @Param("avatar") String avatar);
    /** 更新余额（原子操作，delta为负数时自动检测余额是否充足） */
    int updateBalance(@Param("id") Long id, @Param("delta") BigDecimal delta);
    /** 更新支付密码 */
    int updatePayPassword(@Param("id") Long id, @Param("payPassword") String payPassword);
    /** 统计用户总数 */
    int countTotal();
    /** 统计会员数 */
    int countMembers();
    /** 按角色统计用户数 */
    List<java.util.Map<String, Object>> countByRole();
    /** 按月统计新增用户 */
    List<java.util.Map<String, Object>> countByMonth();
}
