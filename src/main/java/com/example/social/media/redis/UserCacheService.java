package com.example.social.media.redis;

import com.example.social.media.authentication.JwtUtil;
import com.example.social.media.mapper.UserMapper;
import com.example.social.media.model.User;
import com.example.social.media.response.UserResponse;
import com.example.social.media.util.Status;
import com.example.social.media.validations.Validations;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserCacheService {
    private final Validations validations;
    private final UserMapper userMapper;
    private final RedisTemplate<String, UserResponse> redisTemplate;

    public UserResponse getUserFromRedis(Long userId) {
      // Create the Redis key for the user
        String userKey = KeyCreationService.createUserKey(userId);
        log.info("key created for userId {} : {}", userId, userKey);

       try {
           UserResponse userResponse = redisTemplate.opsForValue().get(userKey);

           // If user is found in Redis cache, return it
           if (userResponse != null) {
               log.info("User details fetched from cache for userId: {}", userId);
               Long idIfExists = validations.getFriendIdIfExists(userResponse.getId());
               userResponse.setFriendId(idIfExists);

               String friendStatus = validations.getFriendStatus(userResponse.getId(), JwtUtil.getCurrentUserId());
                userResponse.setStatus(friendStatus);

               return userResponse;
           }
       }catch (RedisConnectionFailureException e){
           log.error("Redis is down, skipping cache for userId {}", userId);
       }
       catch (Exception e) {
           log.error("Unexpected Redis error", e);
       }

        // If not found in cache, fetch from database
        User user = validations.getUserFromDataBase(userId);
        UserResponse convert = userMapper.convert(user);

        // Store the user details in Redis cache for future requests
        addUserToRedis(convert);

        Long idIfExists = validations.getFriendIdIfExists(convert.getId());
        convert.setFriendId(idIfExists);

        String friendStatus = validations.getFriendStatus(convert.getId(), JwtUtil.getCurrentUserId());
        convert.setStatus(friendStatus);


        return convert;

    }

    public void addUserToRedis(UserResponse userResponse){
        String userKey = KeyCreationService.createUserKey(userResponse.getId());
        try {
            redisTemplate.opsForValue().set(userKey, userResponse, 1, TimeUnit.HOURS);
            log.info("User details cached in Redis for userId: {}", userResponse.getId());
        } catch (Exception ex) {
            log.error("Could not cache user in Redis (ignored)");
        }
    }

    public void evictUserCache(Long userId){
        String key = KeyCreationService.createUserKey(userId);
        try {
            Boolean deleted = redisTemplate.delete(key);
            if (deleted != null && deleted) {
                log.info("User with id: {} deleted from cache", userId);
            } else {
                log.info("User with id: {} not found in cache", userId);
            }
        } catch (Exception e) {
            log.error("Unexpected Redis error while deleting user with id: {}", userId, e);
        }
    }
}
