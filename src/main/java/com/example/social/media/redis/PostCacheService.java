package com.example.social.media.redis;

import com.example.social.media.authentication.JwtUtil;
import com.example.social.media.mapper.PostMapper;
import com.example.social.media.model.Post;
import com.example.social.media.repository.PostRepository;
import com.example.social.media.response.PostCountResponse;
import com.example.social.media.response.PostResponse;
import com.example.social.media.validations.Validations;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class PostCacheService {
    private final RedisTemplate<String, PostResponse> redisTemplate;
    private final Validations validations;
    private final PostMapper postMapper;
    private final PostRepository postRepository;

    public PostResponse getPostFromRedis(String postKey ) {
        // Create the Redis key for the post
//        String postKey = KeyCreationService.createPostKey(postId);
//        log.info("key created for postId {} : {}", postId, postKey);

        // Try to get the post from Redis cache
        try{
            PostResponse postResponse = redisTemplate.opsForValue().get(postKey);

           // If post is found in Redis cache, return it
            if (postResponse!=null){
                log.info("Post details fetched from cache for key: {}", postKey);
                PostCountResponse postCountResponse = postRepository.fetchPostStats(postResponse.getId(), JwtUtil.getCurrentUserId());
                postResponse.setIsLiked(postCountResponse.isLiked());
                postResponse.setLikes(postCountResponse.likeCount());
                postResponse.setComments(postCountResponse.commentCount());
                return postResponse;
            }
        }catch (RedisConnectionFailureException e){
            log.error("Redis is down, skipping cache for key {}",postKey );
        } catch (Exception e) {
            log.error("Unexpected Redis error", e);
        }

        return null;
    }

    public void addPostToRedis(PostResponse postResponse,String key){

        try {
            redisTemplate.opsForValue().set(key, postResponse,1l, TimeUnit.HOURS);
            log.info("Post details cached in Redis for key: {}", key);
        } catch (Exception ex) {
            log.error("Could not cache post in Redis (ignored)");
        }
    }

    public void evictPostsByUser(Long userId) {
        String pattern = "postsByUser::*::" + userId + "::*";

        try {
            Set<String> keys = redisTemplate.keys(pattern);
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
                log.info("Evicted {} cached post pages for user {}", keys.size(), userId);
            }
        } catch (Exception e) {
            log.error("Could not evict cached posts for user {} (ignored)", userId);
        }

    }
}
