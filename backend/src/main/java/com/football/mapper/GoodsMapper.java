package com.football.mapper;

import com.football.entity.Goods;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 商品Mapper接口
 */
public interface GoodsMapper {
    List<Goods> findList(@Param("name") String name, @Param("categoryId") Long categoryId, @Param("status") Integer status);
    Goods findById(@Param("id") Long id);
    int insert(Goods goods);
    int update(Goods goods);
    int deleteById(@Param("id") Long id);
    int updateStock(@Param("id") Long id, @Param("delta") int delta);
    int updateSales(@Param("id") Long id, @Param("delta") int delta);
    int countTotal();
    List<Map<String, Object>> salesTop10();
}
