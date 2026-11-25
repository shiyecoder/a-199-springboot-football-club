package com.football.mapper;

import com.football.entity.MatchRegistration;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface MatchRegistrationMapper {
    List<MatchRegistration> findList(@Param("matchId") Long matchId, @Param("userId") Long userId);
    MatchRegistration findByMatchAndUser(@Param("matchId") Long matchId, @Param("userId") Long userId);
    int insert(MatchRegistration registration);
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    int deleteById(@Param("id") Long id);
    int countByMatch(@Param("matchId") Long matchId);
    int deleteByMatch(@Param("matchId") Long matchId);
}
