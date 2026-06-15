package com.example.social.media.redis;

import com.example.social.media.response.ChatMessageResponse;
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
public class ChatCacheService {
    private final RedisTemplate<String, ChatMessageResponse> redisTemplate;

    public ChatMessageResponse getChatFromRedis(String key){
        try {
            ChatMessageResponse chatResponse = redisTemplate.opsForValue().get(key);
            if (chatResponse != null) log.info("Chat details fetched from cache with key: {}", key);
            return chatResponse;
        } catch (RedisConnectionFailureException e) {
            log.error("Redis is down, skipping cache for key {}", key);
        } catch (Exception e) {
            log.error("Unexpected Redis error", e);
        }
        return null;
    }

    public void addChatToRedis(ChatMessageResponse chatResponse, String key){
        try {
            // Use SETNX semantics to avoid overwriting an existing cache entry on subsequent API calls.
            // setIfAbsent returns true when the value was set (key did not exist).

            redisTemplate.opsForValue().set(key, chatResponse,1L, TimeUnit.HOURS);
                log.info("Chat details cached in Redis with key: {}", key);
         } catch (Exception e) {
             log.error("Could not cache Chat in Redis (ignored)", e);
         }
     }

    /**
     * Evict cache entries related to a chat. Assumes keys are stored with pattern: "chatByUser::{userId}::*" or similar.
     * Adjust the pattern to match the rest of your application cache key naming.
     */
    public void evictChatsFromRedis(Long userId1, Long userId2){
        String chatId = KeyCreationService.getChatId(userId1, userId2);
        String pattern = "chat::users::" + chatId + "::*";
        try {
            Set<String> keys = redisTemplate.keys(pattern);
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
                log.info("Evicted {} chat cache entries for userId {}", keys.size(),chatId );
            } else {
                log.info("No chat cache entries found to evict for userId {}", chatId);
            }
        } catch (Exception e) {
            log.error("Could not evict chat cache entries for userId {} (ignored)", chatId);
        }
    }
}
