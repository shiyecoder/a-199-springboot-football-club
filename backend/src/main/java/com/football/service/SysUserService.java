package com.football.service;

import com.football.common.PageResult;
import com.football.entity.SysUser;
import com.football.mapper.SysUserMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 系统用户服务类
 * 处理用户登录、注册、信息管理等业务逻辑
 */
@Service
public class SysUserService {

    @Autowired
    private SysUserMapper userMapper;

    /** 用户登录验证 */
    public SysUser login(String username, String password) {
        SysUser user = userMapper.findByUsername(username);
        if (user == null) return null;
        String md5Pwd = DigestUtils.md5Hex(password);
        if (!md5Pwd.equals(user.getPassword())) return null;
        if (user.getStatus() == 2) return null; // 待审核用户不允许登录
        if (user.getStatus() == 3) return null; // 审核拒绝用户不允许登录
        if (user.getStatus() == 0) return null;
        user.setPassword(null);
        user.setPayPassword(null);
        return user;
    }

    /** 登录前检查用户状态（提供更精确的提示信息） */
    public String checkLoginStatus(String username, String password) {
        SysUser user = userMapper.findByUsername(username);
        if (user == null) return "用户名或密码错误";
        String md5Pwd = DigestUtils.md5Hex(password);
        if (!md5Pwd.equals(user.getPassword())) return "用户名或密码错误";
        if (user.getStatus() == 2) return "您的账号正在审核中，请等待管理员审核通过";
        if (user.getStatus() == 3) return "您的账号审核未通过，请联系管理员";
        if (user.getStatus() == 0) return "您的账号已被禁用，请联系管理员";
        return null;
    }

    /** 用户注册（注册后为待审核状态，需管理员审核通过） */
    public boolean register(SysUser user) {
        if (userMapper.findByUsername(user.getUsername()) != null) return false;
        user.setPassword(DigestUtils.md5Hex(user.getPassword()));
        if (user.getRoleId() == null) user.setRoleId(3L);
        user.setStatus(2); // 待审核状态
        userMapper.insert(user);
        return true;
    }

    /** 审核用户：通过(status=1)或拒绝(status=3) */
    public int audit(Long id, Integer status) {
        SysUser user = new SysUser();
        user.setId(id);
        user.setStatus(status);
        return userMapper.update(user);
    }

    /** 分页查询用户列表 */
    public PageResult<SysUser> findPage(int pageNum, int pageSize, String username, String realName, Long roleId, Integer status) {
        return findPage(pageNum, pageSize, username, realName, roleId, status, null);
    }

    /** 分页查询用户列表（支持手机号搜索） */
    public PageResult<SysUser> findPage(int pageNum, int pageSize, String username, String realName, Long roleId, Integer status, String phone) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysUser> list = userMapper.findList(username, realName, roleId, status, phone);
        list.forEach(u -> u.setPassword(null));
        PageInfo<SysUser> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), list);
    }

    /** 根据ID查询 */
    public SysUser findById(Long id) {
        SysUser user = userMapper.findById(id);
        if (user != null) {
            user.setPassword(null);
            user.setPayPassword(null);
        }
        return user;
    }

    /** 检查用户是否已设置支付密码 */
    public boolean hasPayPassword(Long id) {
        SysUser user = userMapper.findById(id);
        return user != null && user.getPayPassword() != null && !user.getPayPassword().isEmpty();
    }

    /** 新增用户 */
    public int add(SysUser user) {
        if (userMapper.findByUsername(user.getUsername()) != null) return -1;
        user.setPassword(DigestUtils.md5Hex(user.getPassword()));
        return userMapper.insert(user);
    }

    /** 更新用户信息 */
    public int update(SysUser user) {
        return userMapper.update(user);
    }

    /** 删除用户 */
    public int delete(Long id) {
        return userMapper.deleteById(id);
    }

    /** 修改密码 */
    public boolean updatePassword(Long id, String oldPassword, String newPassword) {
        SysUser user = userMapper.findById(id);
        if (user == null) return false;
        if (!DigestUtils.md5Hex(oldPassword).equals(user.getPassword())) return false;
        userMapper.updatePassword(id, DigestUtils.md5Hex(newPassword));
        return true;
    }

    /** 更新头像 */
    public int updateAvatar(Long id, String avatar) {
        return userMapper.updateAvatar(id, avatar);
    }

    /** 设置支付密码 */
    public boolean setPayPassword(Long id, String payPassword) {
        userMapper.updatePayPassword(id, DigestUtils.md5Hex(payPassword));
        return true;
    }

    /** 修改支付密码 */
    public boolean updatePayPassword(Long id, String oldPayPassword, String newPayPassword) {
        SysUser user = userMapper.findById(id);
        if (user == null || user.getPayPassword() == null) return false;
        if (!DigestUtils.md5Hex(oldPayPassword).equals(user.getPayPassword())) return false;
        userMapper.updatePayPassword(id, DigestUtils.md5Hex(newPayPassword));
        return true;
    }

    /** 验证支付密码 */
    public boolean verifyPayPassword(Long id, String payPassword) {
        SysUser user = userMapper.findById(id);
        if (user == null || user.getPayPassword() == null) return false;
        return DigestUtils.md5Hex(payPassword).equals(user.getPayPassword());
    }

    /** 获取用户余额 */
    public BigDecimal getBalance(Long id) {
        SysUser user = userMapper.findById(id);
        return user != null ? (user.getBalance() != null ? user.getBalance() : BigDecimal.ZERO) : BigDecimal.ZERO;
    }

    /** 充值余额 */
    public boolean rechargeBalance(Long id, BigDecimal amount) {
        return userMapper.updateBalance(id, amount) > 0;
    }

    /** 统计数据 */
    public int countTotal() { return userMapper.countTotal(); }
    public int countMembers() { return userMapper.countMembers(); }
    public List<Map<String, Object>> countByRole() { return userMapper.countByRole(); }
    public List<Map<String, Object>> countByMonth() { return userMapper.countByMonth(); }
}
