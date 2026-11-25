package com.football.service;

import com.football.common.PageResult;
import com.football.entity.Player;
import com.football.mapper.PlayerMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;

/**
 * 球员服务类
 */
@Service
public class PlayerService {

    @Autowired
    private PlayerMapper playerMapper;

    public PageResult<Player> findPage(int pageNum, int pageSize, String name, String position, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<Player> list = playerMapper.findList(name, position, status);
        PageInfo<Player> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), list);
    }

    public Player findById(Long id) { return playerMapper.findById(id); }
    public int add(Player player) { return playerMapper.insert(player); }
    public int update(Player player) { return playerMapper.update(player); }
    public int delete(Long id) { return playerMapper.deleteById(id); }
    public int countTotal() { return playerMapper.countTotal(); }
    public List<Map<String, Object>> countByPosition() { return playerMapper.countByPosition(); }
    public List<Map<String, Object>> countByStatus() { return playerMapper.countByStatus(); }
}
