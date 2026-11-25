package com.football.mapper;

import com.football.entity.Announcement;
import com.football.entity.AnnouncementComment;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

public interface AnnouncementMapper {
    List<Announcement> findList(@Param("title") String title, @Param("type") String type, @Param("status") Integer status);
    Announcement findById(@Param("id") Long id);
    int insert(Announcement ann);
    int update(Announcement ann);
    int deleteById(@Param("id") Long id);
    int incrementViewCount(@Param("id") Long id);
    int countTotal();
    List<Map<String, Object>> countByType();
    List<AnnouncementComment> findComments(@Param("announcementId") Long announcementId);
    int insertComment(AnnouncementComment comment);
    int deleteComment(@Param("id") Long id);
}
