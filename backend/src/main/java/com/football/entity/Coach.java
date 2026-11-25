package com.football.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 教练实体类
 */
@Data
public class Coach {
    private Long id;
    private Long userId;
    private String name;
    private String speciality;
    private String certificate;
    private Integer experience;
    private String photo;
    private String phone;
    private Integer status;
    private String description;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
}
