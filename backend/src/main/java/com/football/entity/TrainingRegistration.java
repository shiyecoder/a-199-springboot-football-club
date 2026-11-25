package com.football.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 训练报名记录实体类
 */
@Data
public class TrainingRegistration {
    private Long id;
    private Long trainingId;
    private Long userId;
    private Integer status;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    /** 训练主题（非数据库字段） */
    private String trainingTitle;
    /** 用户姓名（非数据库字段） */
    private String userName;
    /** 训练日期（非数据库字段） */
    private String trainingDate;
}
