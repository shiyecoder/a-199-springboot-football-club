package com.football.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class Course {
    private Long id;
    private String name;
    private Long coachId;
    private String category;
    private String coverImage;
    private String weekDay;
    private String startTime;
    private String endTime;
    private String location;
    private Integer maxStudents;
    private Integer currentStudents;
    private BigDecimal price;
    private String description;
    private Integer status;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
    private String coachName;
}
