package com.football.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 会员充值记录实体类
 */
@Data
public class MemberRecharge {
    private Long id;
    private Long userId;
    private BigDecimal amount;
    private Integer duration;
    private Integer payStatus;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    /** 用户名（非数据库字段） */
    private String userName;
}
