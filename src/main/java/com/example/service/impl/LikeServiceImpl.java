package com.example.service.impl;

import com.example.mapper.LikeMapper;
import com.example.pojo.Like;
import com.example.service.LikeService;
import com.example.util.ThreadLocalUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

@Service
public class LikeServiceImpl implements LikeService {
    @Autowired
    private LikeMapper likeMapper;
    
    @Override
    public void addLike(Integer articleId) {
        Map<String, Object> map = ThreadLocalUtil.get();
        Integer userId = (Integer) map.get("id");
        
        // 检查是否已经点赞
        Like like = likeMapper.selectByArticleIdAndUserId(articleId, userId);
        if (like == null) {
            Like newLike = new Like();
            newLike.setArticleId(articleId);
            newLike.setUserId(userId);
            newLike.setCreateTime(LocalDateTime.now());
            likeMapper.insert(newLike);
        }
    }
    
    @Override
    public void removeLike(Integer articleId) {
        Map<String, Object> map = ThreadLocalUtil.get();
        Integer userId = (Integer) map.get("id");
        likeMapper.delete(articleId, userId);
    }
    
    @Override
    public boolean isLiked(Integer articleId) {
        Map<String, Object> map = ThreadLocalUtil.get();
        Integer userId = (Integer) map.get("id");
        Like like = likeMapper.selectByArticleIdAndUserId(articleId, userId);
        return like != null;
    }
    
    @Override
    public Integer getLikeCount(Integer articleId) {
        return likeMapper.countByArticleId(articleId);
    }
}
