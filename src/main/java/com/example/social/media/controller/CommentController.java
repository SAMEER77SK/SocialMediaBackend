package com.example.social.media.controller;

import com.example.social.media.request.CommentRequest;
import com.example.social.media.request.PaginationRequest;
import com.example.social.media.response.CommentResponse;
import com.example.social.media.service.CommentService;
import com.example.social.media.util.RequestType;
import jakarta.persistence.GeneratedValue;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/comment")
@CrossOrigin(origins = "*")
public class CommentController {
    private final CommentService commentService;

    @PostMapping("/create")
    public ResponseEntity<CommentResponse> createComment(@RequestBody CommentRequest commentRequest){
        commentRequest.setRequestType(RequestType.CREATE);
        return commentService.commentOperations(commentRequest);
    }

    @GetMapping("/getByPost/{id}")
    public ResponseEntity<CommentResponse> getCommentsByPost(@PathVariable Long id,
                                                             @RequestParam(defaultValue = "0") int pageNumber,
    @RequestParam(defaultValue = "10") int pageSize,
    @RequestParam(defaultValue = "createdAt") String sortBy,
    @RequestParam(defaultValue = "desc") String sortDir) {
        PaginationRequest paginationRequest = PaginationRequest.builder().pageNumber(pageNumber).pageSize(pageSize).sortBy(sortBy).sortDir(sortDir).build();
        CommentRequest request = CommentRequest.builder().paginationRequest(paginationRequest).requestType(RequestType.FETCH_ALL).post(id).build();
        return commentService.commentOperations(request);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<CommentResponse> update(@PathVariable Long id,@RequestBody CommentRequest request) {
        request.setRequestType(RequestType.UPDATE);
        request.setId(id);
        return commentService.commentOperations(request);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<CommentResponse> delete(@PathVariable Long id) {
        CommentRequest request = CommentRequest.builder().requestType(RequestType.DELETE).id(id).build();
        return commentService.commentOperations(request);
    }

    @GetMapping("/getReplies/{id}")
    public ResponseEntity<CommentResponse> getReplies(@PathVariable Long id,
                                                     @RequestParam(defaultValue = "0") int pageNumber,
                                                     @RequestParam(defaultValue = "10") int pageSize) {
        PaginationRequest paginationRequest = PaginationRequest.builder().pageNumber(pageNumber).pageSize(pageSize).build();
        CommentRequest request = CommentRequest.builder().paginationRequest(paginationRequest).requestType(RequestType.FETCH).id(id).build();
        return commentService.commentOperations(request);
    }
}
