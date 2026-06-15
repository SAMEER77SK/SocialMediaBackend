package com.example.social.media.controller;

import com.example.social.media.request.PaginationRequest;
import com.example.social.media.request.PostRequest;
import com.example.social.media.response.PostResponse;
import com.example.social.media.service.PostService;
import com.example.social.media.util.RequestType;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/post")
@CrossOrigin(origins = "*")
public class PostController {
    private final PostService postService;

    @PostMapping(value = "/create", consumes = {"multipart/form-data"})
    public ResponseEntity<PostResponse> postOperations(@ModelAttribute PostRequest request) {
        request.setRequestType(RequestType.CREATE);
        return postService.postOperations(request);
    }

    @GetMapping("/get/{id}")
    public ResponseEntity<PostResponse> getPostById(@PathVariable Long id) {
        PostRequest request = PostRequest.builder().id(id).requestType(RequestType.FETCH).build();
        return postService.postOperations(request);
    }

    @GetMapping("/getAllPostsByUser/{id}")
    public ResponseEntity<PostResponse> getAllPostsByUser(@PathVariable Long id,
                                                          @RequestParam(defaultValue = "0") int pageNumber,
                                                          @RequestParam(defaultValue = "3") int pageSize,
                                                          @RequestParam(defaultValue = "createdAt") String sortBy,
                                                          @RequestParam(defaultValue = "desc") String sortDir
    ) {
        PaginationRequest paginationRequest = PaginationRequest.builder()
                .pageNumber(pageNumber)
                .pageSize(pageSize)
                .sortBy(sortBy)
                .sortDir(sortDir)
                .build();
        PostRequest request = PostRequest.builder()
                .paginationRequest(paginationRequest)
                .userId(id)
                .requestType(RequestType.FETCH_ALL_POSTS_BY_USER).build();
        return postService.postOperations(request);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<PostResponse> deletePostById(@PathVariable Long id) {
        PostRequest request = PostRequest.builder().id(id).requestType(RequestType.DELETE).build();
        return postService.postOperations(request);
    }
    @PutMapping(value = "/update/{id}", consumes = {"multipart/form-data"})
    public ResponseEntity<PostResponse> updatePostById(@PathVariable Long id, @ModelAttribute PostRequest request) {
        request.setId(id);
        request.setRequestType(RequestType.UPDATE);
        return postService.postOperations(request);

    }
    @GetMapping("/feed")
    public ResponseEntity<PostResponse> getFeed( @RequestParam(defaultValue = "0") int pageNumber,
                                                 @RequestParam(defaultValue = "5") int pageSize) {
        PaginationRequest paginationRequest = PaginationRequest.builder()
                .pageNumber(pageNumber)
                .pageSize(pageSize).build();
        PostRequest request = PostRequest.builder()
                .requestType(RequestType.FEED)
                .paginationRequest(paginationRequest).build();
        return postService.postOperations(request);
    }

    @GetMapping("/recommendPosts")
    public ResponseEntity<PostResponse> recommendPosts(@RequestParam(defaultValue = "5") Long topk,
                                                       @RequestParam(defaultValue = "") String query) {
        PostRequest request = PostRequest.builder()
                .requestType(RequestType.RECOMMEND_POSTS)
                .topk(topk)
                .query(query)
                .build();
        return postService.postOperations(request);
    }
}

