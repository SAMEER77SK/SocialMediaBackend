package com.example.social.media.redis;

import com.example.social.media.response.CommentResponse;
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
public class CommentCacheService {
    private final RedisTemplate<String,CommentResponse> redisTemplate;

    public CommentResponse getCommentFromRedis(String key){
        try {
            CommentResponse commentResponse = redisTemplate.opsForValue().get(key);
            if (commentResponse!=null)log.info("Comment details fetched from cache with key: {}", key);
            return commentResponse;
        } catch (RedisConnectionFailureException e){
            log.error("Redis is down, skipping cache for key {}", key);
        } catch (Exception e) {
            log.error("Unexpected Redis error", e);
        }
        return null;
    }

    public void addCommentToRedis(String key ,CommentResponse commentResponse){

//        String key = KeyCreationService.createCommentsByPostKey(commentResponse.getPostId(), commentResponse.getPageNumber(), commentResponse.getPageSize());

        try {
            redisTemplate.opsForValue().set(key, commentResponse,1l, TimeUnit.HOURS);
            log.info("Comment details cached in Redis with key: {}", key);
        } catch (Exception e) {
            log.error("Could not cache comment in Redis (ignored)");
        }
    }

    public void evictCommentFromRedis(Long postId) {
        String pattern = "commentsByPost::" + postId + "::*";
       try {
           Set<String> keys = redisTemplate.keys(pattern);
           if (keys != null && !keys.isEmpty()) {
               redisTemplate.delete(keys);
               log.info("Evicted {} comment cache entries for postId {}", keys.size(), postId);
           } else {
               log.info("No comment cache entries found to evict for postId {}", postId);
           }
       } catch (Exception e) {
           log.error("Could not evict comment cache entries for postId {} (ignored)", postId);
       }
    }

    public void evictRepliesFromRedis(Long commentId){
        String pattern = "repliesByComment::"+commentId+"::*";
        try {
            Set<String> keys = redisTemplate.keys(pattern);
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
                log.info("Evicted {} reply cache entries for commentId {}", keys.size(), commentId);
            } else {
                log.info("No reply cache entries found to evict for commentId {}", commentId);
            }
        } catch (Exception e) {
            log.error("Could not evict reply cache entries for commentId {} (ignored)", commentId);
        }
    }
}
