package com.football.mapper;

import com.football.entity.Player;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 球员Mapper接口
 */
public interface PlayerMapper {
    List<Player> findList(@Param("name") String name, @Param("position") String position, @Param("status") Integer status);
    Player findById(@Param("id") Long id);
    int insert(Player player);
    int update(Player player);
    int deleteById(@Param("id") Long id);
    int countTotal();
    List<Map<String, Object>> countByPosition();
    List<Map<String, Object>> countByStatus();
}
