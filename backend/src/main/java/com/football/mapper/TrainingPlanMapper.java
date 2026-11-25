package com.football.mapper;

import com.football.entity.TrainingPlan;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 训练计划Mapper接口
 */
public interface TrainingPlanMapper {
    List<TrainingPlan> findList(@Param("title") String title, @Param("coachId") Long coachId, @Param("status") Integer status);
    TrainingPlan findById(@Param("id") Long id);
    int insert(TrainingPlan plan);
    int update(TrainingPlan plan);
    int deleteById(@Param("id") Long id);
    int updateCurrentPlayers(@Param("id") Long id, @Param("delta") int delta);
    int countTotal();
    List<Map<String, Object>> countByType();
    List<Map<String, Object>> countByMonth();
}
