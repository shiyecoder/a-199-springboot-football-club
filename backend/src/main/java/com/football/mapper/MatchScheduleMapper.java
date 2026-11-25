package com.football.mapper;

import com.football.entity.MatchSchedule;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

public interface MatchScheduleMapper {
    List<MatchSchedule> findList(@Param("title") String title, @Param("matchType") String matchType,
                                  @Param("coachId") Long coachId, @Param("status") Integer status);
    MatchSchedule findById(@Param("id") Long id);
    int insert(MatchSchedule match);
    int update(MatchSchedule match);
    int deleteById(@Param("id") Long id);
    int countTotal();
    List<Map<String, Object>> countByType();
    List<Map<String, Object>> countByMonth();
}
