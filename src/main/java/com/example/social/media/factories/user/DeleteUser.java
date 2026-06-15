package com.example.social.media.factories.user;

import com.example.social.media.redis.UserCacheService;
import com.example.social.media.repository.UserRepository;
import com.example.social.media.request.UserRequest;
import com.example.social.media.response.UserResponse;
import com.example.social.media.util.RequestType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DeleteUser implements UserOperation {
    private final UserRepository userRepository;
    private final UserCacheService userCacheService;
    @Override
    public RequestType getRequestType() {
        return RequestType.DELETE;
    }

    @Override
    public UserResponse perform(UserRequest request) {
        userRepository.deleteById(request.getId());
        userCacheService.evictUserCache(request.getId());
        return UserResponse.builder()
                .message("User deleted successfully")
                .build();
    }

}
