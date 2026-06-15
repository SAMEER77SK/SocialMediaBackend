package com.example.social.media.factories.likes;
import com.example.social.media.mapper.LikeMapper;
import com.example.social.media.model.Likes;
import com.example.social.media.redis.KeyCreationService;
import com.example.social.media.redis.LikesCacheService;
import com.example.social.media.repository.LikeRepository;
import com.example.social.media.request.LikeRequest;
import com.example.social.media.response.LikeResponse;
import com.example.social.media.util.RequestType;
import com.example.social.media.validations.Validations;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class FetchAllLikesByPost implements LikeOperation{
    private final LikeRepository likeRepository;
    private final LikeMapper likeMapper;
    private final Validations validations;
    private final LikesCacheService likesCacheService;

    @Override
    public RequestType getRequestType() {
        return RequestType.FETCH_ALL;
    }

    @Override
    public LikeResponse perform(LikeRequest request) {

        // Check cache first
        String key = KeyCreationService.createLikesByPostKey(request.getPostId(), request.getPaginationRequest().getPageNumber(), request.getPaginationRequest().getPageSize());
        LikeResponse likeFromRedis = likesCacheService.getLikeFromRedis(key);
        if (likeFromRedis != null) {
            return likeFromRedis;
        }

        // If not in cache, fetch from database
        Pageable pageable = validations.createPageable(request.getPaginationRequest());
        Page<Likes> page = likeRepository.findByPostId(request.getPostId(),pageable);
        List<Likes> likes = page.getContent();

        log.info("Fetched {} likes for post with id {}", likes.size(), request.getPostId());

        List<LikeResponse> responseList = likes.stream().map(likeMapper::convert).toList();


        LikeResponse likeResponse = LikeResponse.builder()
                .likes(responseList)
                .message("Likes fetched successfully")
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();

        // Store in cache for future requests
        likesCacheService.addLikeToRedis(likeResponse, key);

        return likeResponse;
    }
}
