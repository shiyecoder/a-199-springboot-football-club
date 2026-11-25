package com.football.mapper;

import com.football.entity.TrainingRegistration;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 训练报名Mapper接口
 */
public interface TrainingRegistrationMapper {
    List<TrainingRegistration> findList(@Param("trainingId") Long trainingId, @Param("userId") Long userId);
    TrainingRegistration findById(@Param("id") Long id);
    TrainingRegistration findByTrainingAndUser(@Param("trainingId") Long trainingId, @Param("userId") Long userId);
    int insert(TrainingRegistration reg);
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    int deleteById(@Param("id") Long id);
}
