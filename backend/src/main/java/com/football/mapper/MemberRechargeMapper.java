package com.football.mapper;

import com.football.entity.MemberRecharge;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 会员充值记录Mapper接口
 */
public interface MemberRechargeMapper {
    List<MemberRecharge> findList(@Param("userId") Long userId);
    int insert(MemberRecharge recharge);
}
