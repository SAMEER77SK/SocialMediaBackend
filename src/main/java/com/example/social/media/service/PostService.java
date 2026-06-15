package com.example.social.media.service;

import com.example.social.media.request.PostRequest;
import com.example.social.media.response.PostResponse;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface PostService {
    ResponseEntity<PostResponse> postOperations(PostRequest request);

    List<PostResponse> getAll();
}

