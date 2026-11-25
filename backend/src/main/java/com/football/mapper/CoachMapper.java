package com.football.mapper;

import com.football.entity.Coach;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 教练Mapper接口
 */
public interface CoachMapper {
    List<Coach> findList(@Param("name") String name, @Param("status") Integer status);
    List<Coach> findAll();
    Coach findById(@Param("id") Long id);
    int insert(Coach coach);
    int update(Coach coach);
    int deleteById(@Param("id") Long id);
    int countTotal();
}
