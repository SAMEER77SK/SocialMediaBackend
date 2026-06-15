package com.example.social.media.factories.comment;

import com.example.social.media.mapper.CommentMapper;
import com.example.social.media.model.Comment;
import com.example.social.media.model.Post;
import com.example.social.media.redis.CommentCacheService;
import com.example.social.media.redis.KeyCreationService;
import com.example.social.media.repository.CommentRepository;
import com.example.social.media.repository.PostRepository;
import com.example.social.media.request.CommentRequest;
import com.example.social.media.response.CommentResponse;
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
public class FetchAllCommentsByPost implements CommentOperation{
    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final Validations validations;
    private final CommentMapper commentMapper;
    private final CommentCacheService commentCacheService;


    @Override
    public RequestType getRequestType() {
        return RequestType.FETCH_ALL;
    }

    @Override
    public CommentResponse perform(CommentRequest request) {

        String key = KeyCreationService.createCommentsByPostKey(request.getPost(), request.getPaginationRequest().getPageNumber(), request.getPaginationRequest().getPageSize());
        CommentResponse commentFromRedis = commentCacheService.getCommentFromRedis(key);

        if (commentFromRedis != null) {
            return commentFromRedis;
        }

        Post post = postRepository.findById(request.getPost()).orElseThrow(() -> new RuntimeException("post not found, invalid post id"));
        Pageable pageable = validations.createPageable(request.getPaginationRequest());
        Page<Comment> page = commentRepository.findCommentsByPost(post.getId(),pageable);
        List<Comment> comments = page.getContent();
        List<CommentResponse> commentResponses = comments.stream().map(commentMapper::convert).toList();

        log.info("Fetched {} comments for post id: {}", commentResponses.size(), request.getPost());

        CommentResponse commentResponse = CommentResponse.builder()
                .comments(commentResponses)
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .message("Comments fetched successfully")
                .build();

        // Store in cache
        commentCacheService.addCommentToRedis(key,commentResponse);

        return commentResponse;
    }
}
