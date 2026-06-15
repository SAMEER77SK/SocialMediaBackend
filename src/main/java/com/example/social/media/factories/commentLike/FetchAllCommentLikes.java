package com.example.social.media.factories.commentLike;

import com.example.social.media.mapper.CommentLikeMapper;
import com.example.social.media.model.CommentLike;
import com.example.social.media.redis.CommentLikeCacheService;
import com.example.social.media.redis.KeyCreationService;
import com.example.social.media.repository.CommentLikeRepository;
import com.example.social.media.request.CommentLikeRequest;
import com.example.social.media.request.PaginationRequest;
import com.example.social.media.response.CommentLikeResponse;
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
public class FetchAllCommentLikes implements CommentLikeOperation{
    private final CommentLikeRepository commentLikeRepository;
    private final Validations validations;
    private final CommentLikeMapper commentLikeMapper;
    private final CommentLikeCacheService commentLikeCacheService;

    @Override
    public RequestType getRequestType() {
        return RequestType.FETCH_ALL;
    }

    @Override
    public CommentLikeResponse perform(CommentLikeRequest request) {
        log.info("Fetching all likes for comment ID: {}", request.getCommentId());
        PaginationRequest paginationRequest = request.getPaginationRequest();
        String key = KeyCreationService.createCommentLikesByCommentKey(request.getCommentId(), paginationRequest.getPageNumber(), paginationRequest.getPageSize());
        CommentLikeResponse commentLikesFromRedis = commentLikeCacheService.getCommentLikeFromRedis(key);
        if (commentLikesFromRedis != null) {
            log.info("Returning cached likes for comment ID: {} from Redis", request.getCommentId());
            return commentLikesFromRedis;
        }

        Pageable pageable = validations.createPageable(paginationRequest);

        Page<CommentLike> page = commentLikeRepository.findByComment_Id(request.getCommentId(),pageable);

            List<CommentLike> commentLikes = page.getContent();
            log.info("Fetched {} likes for comment ID: {}", commentLikes.size(), request.getCommentId());

        List<CommentLikeResponse> responses = commentLikes.stream().map(commentLikeMapper::convertToResponse).toList();


        CommentLikeResponse commentLikeResponse = CommentLikeResponse.builder()
                .commentLikes(responses)
                .message("Fetched " + responses.size() + " likes for comment ID: " + request.getCommentId())
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .build();

        commentLikeCacheService.addCommentLikeToRedis(commentLikeResponse,key);

        return commentLikeResponse;
    }
}
