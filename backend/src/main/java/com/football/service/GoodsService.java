package com.football.service;

import com.football.common.PageResult;
import com.football.entity.Goods;
import com.football.mapper.GoodsMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;

/**
 * 商品服务类
 */
@Service
public class GoodsService {

    @Autowired
    private GoodsMapper goodsMapper;

    public PageResult<Goods> findPage(int pageNum, int pageSize, String name, Long categoryId, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<Goods> list = goodsMapper.findList(name, categoryId, status);
        PageInfo<Goods> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), list);
    }

    public Goods findById(Long id) { return goodsMapper.findById(id); }
    public int add(Goods goods) { return goodsMapper.insert(goods); }
    public int update(Goods goods) { return goodsMapper.update(goods); }
    public int delete(Long id) { return goodsMapper.deleteById(id); }
    public int countTotal() { return goodsMapper.countTotal(); }
    public List<Map<String, Object>> salesTop10() { return goodsMapper.salesTop10(); }
}
