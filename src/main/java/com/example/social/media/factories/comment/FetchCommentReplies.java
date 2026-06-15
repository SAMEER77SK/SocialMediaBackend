package com.example.social.media.factories.comment;

import com.example.social.media.mapper.CommentMapper;
import com.example.social.media.model.Comment;
import com.example.social.media.redis.CommentCacheService;
import com.example.social.media.redis.KeyCreationService;
import com.example.social.media.repository.CommentRepository;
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
public class FetchCommentReplies implements CommentOperation{
    private final CommentRepository commentRepository;
    private final CommentMapper commentMapper;
    private final Validations validations;
    private final CommentCacheService commentCacheService;

    @Override
    public RequestType getRequestType() {
        return RequestType.FETCH;
    }

    @Override
    public CommentResponse perform(CommentRequest request) {

        String key = KeyCreationService.createRepliesByCommentKey(request.getId(), request.getPaginationRequest().getPageNumber(), request.getPaginationRequest().getPageSize());
        CommentResponse repliesFromRedis = commentCacheService.getCommentFromRedis(key);
        if (repliesFromRedis != null) {
            return repliesFromRedis;
        }

        Pageable pageable = validations.createPageable(request.getPaginationRequest());
        Page<Comment> page = commentRepository.findReplies(request.getId(), pageable);
        List<Comment> replies = page.getContent();
        List<CommentResponse> replyResponses = replies.stream().map(commentMapper::convert).toList();
//        Comment parentComment = replies.get(0).getParentComment();
//        CommentResponse parentCommentResponse = commentMapper.convert(parentComment);// Get parent comment details

        CommentResponse commentResponse = CommentResponse.builder()
//                .parentComment(parentCommentResponse)
                .comments(replyResponses)
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .message("Replies fetched successfully")
                .build();

        commentCacheService.addCommentToRedis(key,commentResponse);

        return commentResponse;
    }
}
