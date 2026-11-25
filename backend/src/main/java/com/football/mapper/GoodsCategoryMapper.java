package com.football.mapper;

import com.football.entity.GoodsCategory;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 商品分类Mapper接口
 */
public interface GoodsCategoryMapper {
    List<GoodsCategory> findAll();
    List<GoodsCategory> findList(@Param("name") String name);
    GoodsCategory findById(@Param("id") Long id);
    int insert(GoodsCategory category);
    int update(GoodsCategory category);
    int deleteById(@Param("id") Long id);
}
