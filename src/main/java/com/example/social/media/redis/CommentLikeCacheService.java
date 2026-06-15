package com.example.social.media.redis;

import com.example.social.media.response.CommentLikeResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
@RequiredArgsConstructor
public class CommentLikeCacheService {
    private final RedisTemplate<String, CommentLikeResponse> redisTemplate;

    public CommentLikeResponse getCommentLikeFromRedis(String key){
        try {
            CommentLikeResponse commentLikeResponse = redisTemplate.opsForValue().get(key);
            if (commentLikeResponse!=null)log.info("Comment Like details fetched from cache with key: {}", key);
            return commentLikeResponse;
        } catch (RedisConnectionFailureException e) {
            log.error("Redis is down, skipping cache for key {}", key);
        } catch (Exception e) {
            log.error("Unexpected Redis error", e);
        }
        return null;
    }

    public void addCommentLikeToRedis(CommentLikeResponse commentLikeResponse,String key){
        try {
            redisTemplate.opsForValue().set(key,commentLikeResponse,1l, TimeUnit.HOURS);
            log.info("Comment Like details cached in Redis with key: {}", key);
        } catch (Exception e) {
            log.error("Could not cache Comment like in Redis (ignored)");
        }
    }

    public void evictCommentLikesFromRedis(Long commentId){
        String pattern = "commentLikesByPost::" + commentId + "::*";

       try {
           Set<String> keys = redisTemplate.keys(pattern);
           if (keys != null && !keys.isEmpty()) {
               redisTemplate.delete(keys);
               log.info("Evicted {} comment like cache entries for commentId {}", keys.size(), commentId);
           } else {
               log.info("No comment like cache entries found to evict for commentId {}", commentId);
           }
       } catch (Exception e) {
                log.error("Could not evict comment like cache entries for commentId {} (ignored)", commentId);
       }
    }
}
