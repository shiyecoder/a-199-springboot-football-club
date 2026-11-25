package com.football.service;

import com.football.common.PageResult;
import com.football.entity.MemberRecharge;
import com.football.entity.SysUser;
import com.football.mapper.MemberRechargeMapper;
import com.football.mapper.SysUserMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 会员充值服务类
 */
@Service
public class MemberRechargeService {

    @Autowired
    private MemberRechargeMapper rechargeMapper;
    @Autowired
    private SysUserMapper userMapper;

    public PageResult<MemberRecharge> findPage(int pageNum, int pageSize, Long userId) {
        PageHelper.startPage(pageNum, pageSize);
        List<MemberRecharge> list = rechargeMapper.findList(userId);
        PageInfo<MemberRecharge> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), list);
    }

    /** 会员充值（余额支付） */
    @Transactional
    public String recharge(MemberRecharge recharge, String payPassword) {
        SysUser user = userMapper.findById(recharge.getUserId());
        if (user == null) return "用户不存在";
        if (user.getPayPassword() == null || user.getPayPassword().isEmpty()) return "请先设置支付密码";
        if (!DigestUtils.md5Hex(payPassword).equals(user.getPayPassword())) return "支付密码错误";

        int result = userMapper.updateBalance(recharge.getUserId(), recharge.getAmount().negate());
        if (result == 0) return "余额不足，请先充值";

        recharge.setPayStatus(1);
        rechargeMapper.insert(recharge);

        Date baseDate = (user.getIsMember() == 1 && user.getMemberExpireTime() != null && user.getMemberExpireTime().after(new Date()))
                ? user.getMemberExpireTime() : new Date();
        Calendar cal = Calendar.getInstance();
        cal.setTime(baseDate);
        cal.add(Calendar.MONTH, recharge.getDuration());
        SysUser update = new SysUser();
        update.setId(recharge.getUserId());
        update.setIsMember(1);
        update.setMemberExpireTime(cal.getTime());
        userMapper.update(update);
        return null;
    }
}
