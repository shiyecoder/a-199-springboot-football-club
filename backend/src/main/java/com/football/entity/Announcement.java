package com.football.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 赛事公告实体类
 */
@Data
public class Announcement {
    private Long id;
    private String title;
    private String content;
    private String type;
    private String coverImage;
    private Long authorId;
    private Integer status;
    private Integer viewCount;
    private Integer pinned;
    private String targetUserIds;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
    /** 发布人姓名（非数据库字段） */
    private String authorName;
}
