package com.example.social.media.factories.user;

import com.example.social.media.mapper.UserMapper;
import com.example.social.media.model.User;
import com.example.social.media.redis.KeyCreationService;
import com.example.social.media.redis.UserCacheService;
import com.example.social.media.repository.UserRepository;
import com.example.social.media.request.UserRequest;
import com.example.social.media.response.UserResponse;
import com.example.social.media.util.RequestType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class FetchUser implements UserOperation {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final RedisTemplate<String, UserResponse> redisTemplate;
    private final UserCacheService userCacheService;

//    @Value("${user.key}")
//    private String userKey;

    @Override
    public RequestType getRequestType() {
        return RequestType.FETCH;
    }

    @Override
    public UserResponse perform(UserRequest request) {

        UserResponse response = userCacheService.getUserFromRedis(request.getId());
        return response ;
    }
}
