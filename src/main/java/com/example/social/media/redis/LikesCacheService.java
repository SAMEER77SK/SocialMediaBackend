package com.example.social.media.redis;

import com.example.social.media.response.LikeResponse;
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
public class LikesCacheService {
    private final RedisTemplate<String,LikeResponse> redisTemplate;

    public LikeResponse getLikeFromRedis(String key){
        try {
            LikeResponse likeResponse = redisTemplate.opsForValue().get(key);
            if (likeResponse!=null)log.info("Like details fetched from cache with key: {}", key);
            return likeResponse;
        } catch (RedisConnectionFailureException e) {
            log.error("Redis is down, skipping cache for key {}", key);
        } catch (Exception e) {
            log.error("Unexpected Redis error", e);
        }
        return null;
    }

    public void addLikeToRedis(LikeResponse likeResponse,String key){
        try {
            redisTemplate.opsForValue().set(key,likeResponse,1L, TimeUnit.HOURS);
            log.info("Like details cached in Redis with key: {}", key);
        } catch (Exception e) {
            log.error("Could not cache post in Redis (ignored)");
        }
    }

    public void evictLikesFromRedis(Long postId){
        String pattern = "likesByPost::" + postId + "::*";
       try {
           Set<String> keys = redisTemplate.keys(pattern);
           if (keys != null && !keys.isEmpty()) {
               redisTemplate.delete(keys);
               log.info("Evicted {} like cache entries for postId {}", keys.size(), postId);
           } else {
               log.info("No like cache entries found to evict for postId {}", postId);
           }
       } catch (Exception e) {
              log.error("Could not evict like cache entries for postId {} (ignored)", postId);
       }
    }
}
