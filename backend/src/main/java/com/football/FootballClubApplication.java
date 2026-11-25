package com.football;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 足球俱乐部管理系统启动类
 */
@SpringBootApplication
@MapperScan("com.football.mapper")
public class FootballClubApplication {
    public static void main(String[] args) {
        SpringApplication.run(FootballClubApplication.class, args);
    }
}
