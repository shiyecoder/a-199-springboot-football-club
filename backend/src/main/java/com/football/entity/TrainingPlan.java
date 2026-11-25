package com.football.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 训练计划实体类
 */
@Data
public class TrainingPlan {
    private Long id;
    private String title;
    private Long coachId;
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date trainingDate;
    private String startTime;
    private String endTime;
    private String location;
    private String type;
    private String content;
    private Integer status;
    private Integer maxPlayers;
    private Integer currentPlayers;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
    /** 教练姓名（非数据库字段） */
    private String coachName;
}
