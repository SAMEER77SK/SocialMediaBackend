package com.example.social.media.factories.user;

import com.example.social.media.model.User;
import com.example.social.media.repository.UserRepository;
import com.example.social.media.request.UserRequest;
import com.example.social.media.response.UserResponse;
import com.example.social.media.util.RequestType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class FetchAllUsersForRecommendation implements UserOperation {
    private final UserRepository userRepository;

    @Override
    public RequestType getRequestType() {
        return RequestType.FETCH_ALL_FRIEND_REQUESTS;
    }

    @Override
    public UserResponse perform(UserRequest request) {
        // Implementation for fetching all users for recommendation
        log.info("Fetching all users for recommendation");

        List<User> users = userRepository.findAll();
        log.info("Total users found for recommendation: {}", users.size());

        List<UserResponse> userResponses = users.stream().map(user -> {
            UserResponse response = UserResponse.builder()
                    .id(user.getId())
                    .bio(user.getBio())
                    .build();
            if (response.getBio() == null) {
                response.setBio("");
            }
            return response;
        }).toList();

        log.info("User responses prepared for recommendation: {}", userResponses.size());

        return UserResponse.builder()
                .message("All Users for recommendation fetched successfully")
                .userResponses(userResponses)
                .build();

    }

}
