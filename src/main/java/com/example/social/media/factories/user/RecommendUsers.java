package com.example.social.media.factories.user;

import com.example.social.media.authentication.JwtUtil;
import com.example.social.media.mapper.UserMapper;
import com.example.social.media.model.Location;
import com.example.social.media.model.User;
import com.example.social.media.repository.FriendRepository;
import com.example.social.media.repository.LocationRepository;
import com.example.social.media.repository.UserRepository;
import com.example.social.media.request.RecommendationRequest;
import com.example.social.media.request.UserRequest;
import com.example.social.media.response.RecommendationResponse;
import com.example.social.media.response.UserResponse;
import com.example.social.media.util.RequestType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecommendUsers implements UserOperation{
    private final UserRepository userRepository;
    private final RestTemplate restTemplate;
    private final UserMapper userMapper;
    private final LocationRepository locationRepository;
    private final FriendRepository friendRepository;

    // Inject the AI model’s base URL from application.properties
    @Value("${ai.model.url}")
    private String aiModelUrl;

    @Override
    public RequestType getRequestType() {
        return RequestType.RECOMMEND_USERS;
    }

    @Override
    public UserResponse perform(UserRequest request) {

        /// Get the current logged-in user
        User currentUser = JwtUtil.getCurrentUser();

        /// Prepare the recommendation request using the user's bio
        RecommendationRequest exampleQuery = RecommendationRequest.builder()
                //set the user's bio as the query if not null, else set empty string
                .query(currentUser.getBio() != null ? currentUser.getBio() : "")
                .top_k(request.getTop_k())
                .build();

        /// Call the AI model's recommendation endpoint
//        eRcommendationResponse recommendationResponse = null;
        List<User> bioBased = new ArrayList<>();

        try {
            RecommendationResponse recommendationResponse = restTemplate.postForObject
                    (aiModelUrl + "/recommend", exampleQuery, RecommendationResponse.class);

            /// Fetch recommended users based on the IDs returned by the AI model
            List<Long> ids = recommendationResponse.getUserRecommendations().stream().map(a -> a.getUser_id()).toList();
            bioBased = userRepository.findAllById(ids);
            log.info("Bio-based recommended user IDs: {}", ids);

        } catch (RestClientException e) {
            log.info("Error while calling AI model for recommendations: {}", e.getMessage());
        }

        /// Exclude already connected users from bio-based recommendations
        if (!bioBased.isEmpty()) {
            List<Long> connectedIds = friendRepository.findConnectedUserIds(currentUser.getId());
            bioBased = bioBased.stream()
                    .filter(u -> !connectedIds.contains(u.getId()))
                    .toList();
        }

        /// Fetch users from the same location
        Location location = locationRepository.findByUser_Id(currentUser.getId())
                .orElseThrow(() -> new RuntimeException("Location not found"));
        log.info("Current user location: {}", location.getCity());

        List<User> locationBased = userRepository.findUsersInSameCityExcludingAllRelations(location.getCity(), currentUser.getId());
        log.info("Location-based recommended user count: {}", locationBased.size());

        /// ️ Combine both lists in-memory with score ranking
        Map<Long, User> userMap = new HashMap<>();
        Map<Long, Double> scoreMap = new HashMap<>();

        /// Bio-based users → +2
        for (User user : bioBased) {
            userMap.put(user.getId(), user);
            scoreMap.put(user.getId(), scoreMap.getOrDefault(user.getId(), 0.0) + 2);
        }

        /// Location-based users → +1
        for (User user : locationBased) {
            userMap.putIfAbsent(user.getId(), user);
            scoreMap.put(user.getId(), scoreMap.getOrDefault(user.getId(), 0.0) + 1);
        }

        /// Sort users by score (desc)
        List<User> combined = new ArrayList<>(userMap.values());
        combined.sort((u1, u2) -> Double.compare(
                scoreMap.get(u2.getId()), scoreMap.get(u1.getId())
        ));

        /// Remove current user if present
        combined.removeIf(u -> u.getId().equals(currentUser.getId()));

        // ---- APPLY PAGINATION ----
        int page = request.getPaginationRequest().getPageNumber() ;
        int size = request.getPaginationRequest().getPageSize();

        int startIndex = page * size;
        int endIndex = Math.min(startIndex + size, combined.size());

// avoid index errors
        List<User> paginatedList = new ArrayList<>();
        if (startIndex < combined.size()) {
            paginatedList = combined.subList(startIndex, endIndex);
        }


        /// Convert to response
        List<UserResponse> userResponses = paginatedList.stream()
                .map(userMapper::convert)
                .toList();

        /// Prepare the final response message
        String message;
        if (bioBased.isEmpty() && locationBased.isEmpty()) {
            message = "No recommendations found";
        } else if (bioBased.isEmpty()) {
            message = "Fetched location-based recommendations only";
        } else if (locationBased.isEmpty()) {
            message = "Fetched Bio-based recommendations only";
        } else {
            message = "Recommendations fetched successfully";
        }

        log.info("User Scores: {}", scoreMap);


        return UserResponse.builder()
                .userResponses(userResponses)
                .message(message)
                .build();

    }
}
