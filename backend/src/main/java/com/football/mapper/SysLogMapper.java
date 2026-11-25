package com.football.mapper;

import com.football.entity.SysLog;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface SysLogMapper {
    List<SysLog> findList(@Param("username") String username, @Param("operation") String operation);
    int insert(SysLog log);
    int deleteByIds(@Param("ids") List<Long> ids);
}
