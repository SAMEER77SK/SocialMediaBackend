package com.example.social.media.controller;

import com.example.social.media.request.CommentLikeRequest;
import com.example.social.media.request.PaginationRequest;
import com.example.social.media.response.CommentLikeResponse;
import com.example.social.media.service.CommentLikeService;
import com.example.social.media.util.RequestType;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/commentLike")
public class CommentLikeController {
    private final CommentLikeService commentLikeService;

    @PostMapping("/create")
    public ResponseEntity<CommentLikeResponse> createCommentLike(@RequestBody CommentLikeRequest request) {
        request.setRequestType(RequestType.CREATE);
        return commentLikeService.commentOperations(request);
    }
    @GetMapping("/getAll/{commentId}")
    public ResponseEntity<CommentLikeResponse> getAllCommentLikes(@PathVariable Long commentId,
                                                                  @RequestParam(defaultValue = "0") Integer pageNumber,
                                                                 @RequestParam(defaultValue = "10") Integer pageSize,
                                                                  @RequestParam(defaultValue = "likedAt") String sortBy,
                                                                  @RequestParam(defaultValue = "desc") String sortDir) {
        PaginationRequest paginationRequest = PaginationRequest.builder()
                .pageNumber(pageNumber)
                .pageSize(pageSize)
                .sortBy(sortBy)
                .sortDir(sortDir)
                .build();
        CommentLikeRequest request = CommentLikeRequest.builder()
                .requestType(RequestType.FETCH_ALL)
                .commentId(commentId)
                .paginationRequest(paginationRequest)
                .build();
        return commentLikeService.commentOperations(request);
    }
}
