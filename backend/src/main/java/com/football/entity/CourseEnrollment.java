package com.football.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

@Data
public class CourseEnrollment {
    private Long id;
    private Long courseId;
    private Long userId;
    private Integer status;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    private String courseName;
    private String userName;
    private String category;
    private String weekDay;
    private String userPhone;
    private String userEmail;
    private Integer userGender;
    private Integer userIsMember;
    private String userAvatar;
}
