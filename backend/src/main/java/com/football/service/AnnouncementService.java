package com.football.service;

import com.football.common.PageResult;
import com.football.entity.Announcement;
import com.football.entity.AnnouncementComment;
import com.football.mapper.AnnouncementMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;

@Service
public class AnnouncementService {

    @Autowired
    private AnnouncementMapper annMapper;

    public PageResult<Announcement> findPage(int pageNum, int pageSize, String title, String type, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<Announcement> list = annMapper.findList(title, type, status);
        PageInfo<Announcement> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), list);
    }

    public Announcement findById(Long id) {
        annMapper.incrementViewCount(id);
        return annMapper.findById(id);
    }

    public int add(Announcement ann) { return annMapper.insert(ann); }
    public int update(Announcement ann) { return annMapper.update(ann); }
    public int delete(Long id) { return annMapper.deleteById(id); }
    public int countTotal() { return annMapper.countTotal(); }
    public List<Map<String, Object>> countByType() { return annMapper.countByType(); }

    public List<AnnouncementComment> findComments(Long announcementId) { return annMapper.findComments(announcementId); }
    public int addComment(AnnouncementComment comment) { return annMapper.insertComment(comment); }
    public int deleteComment(Long id) { return annMapper.deleteComment(id); }
}
