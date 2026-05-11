package com.example.service.impl;

import com.example.mapper.CollectionMapper;
import com.example.pojo.Collection;
import com.example.service.CollectionService;
import com.example.util.ThreadLocalUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class CollectionServiceImpl implements CollectionService {
    @Autowired
    private CollectionMapper collectionMapper;
    
    @Override
    public void addCollection(Integer articleId) {
        Map<String, Object> map = ThreadLocalUtil.get();
        Integer userId = (Integer) map.get("id");
        
        // 检查是否已经收藏
        Collection collection = collectionMapper.selectByArticleIdAndUserId(articleId, userId);
        if (collection == null) {
            Collection newCollection = new Collection();
            newCollection.setArticleId(articleId);
            newCollection.setUserId(userId);
            newCollection.setCreateTime(LocalDateTime.now());
            collectionMapper.insert(newCollection);
        }
    }
    
    @Override
    public void removeCollection(Integer articleId) {
        Map<String, Object> map = ThreadLocalUtil.get();
        Integer userId = (Integer) map.get("id");
        collectionMapper.delete(articleId, userId);
    }
    
    @Override
    public boolean isCollected(Integer articleId) {
        Map<String, Object> map = ThreadLocalUtil.get();
        Integer userId = (Integer) map.get("id");
        Collection collection = collectionMapper.selectByArticleIdAndUserId(articleId, userId);
        return collection != null;
    }
    
    @Override
    public List<Collection> getCollectionsByUserId() {
        Map<String, Object> map = ThreadLocalUtil.get();
        Integer userId = (Integer) map.get("id");
        return collectionMapper.selectByUserId(userId);
    }
}
