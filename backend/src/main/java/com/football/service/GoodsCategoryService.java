package com.football.service;

import com.football.common.PageResult;
import com.football.entity.GoodsCategory;
import com.football.mapper.GoodsCategoryMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * 商品分类服务类
 */
@Service
public class GoodsCategoryService {

    @Autowired
    private GoodsCategoryMapper categoryMapper;

    public List<GoodsCategory> findAll() { return categoryMapper.findAll(); }

    public PageResult<GoodsCategory> findPage(int pageNum, int pageSize, String name) {
        PageHelper.startPage(pageNum, pageSize);
        List<GoodsCategory> list = categoryMapper.findList(name);
        PageInfo<GoodsCategory> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), list);
    }

    public GoodsCategory findById(Long id) { return categoryMapper.findById(id); }
    public int add(GoodsCategory category) { return categoryMapper.insert(category); }
    public int update(GoodsCategory category) { return categoryMapper.update(category); }
    public int delete(Long id) { return categoryMapper.deleteById(id); }
}
