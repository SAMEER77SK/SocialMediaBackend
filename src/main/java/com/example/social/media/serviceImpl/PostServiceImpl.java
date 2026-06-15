package com.example.social.media.serviceImpl;

import com.example.social.media.factories.post.PostFactory;
import com.example.social.media.factories.post.PostOperation;
import com.example.social.media.mapper.PostMapper;
import com.example.social.media.repository.PostRepository;
import com.example.social.media.request.PostRequest;
import com.example.social.media.response.PostResponse;
import com.example.social.media.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {
    private final PostFactory postFactory;
    private final PostRepository postRepository;
    private final PostMapper postMapper;

    @Override
    public ResponseEntity<PostResponse> postOperations(PostRequest request) {
        PostOperation postOperation = postFactory.getPostOperation(request.getRequestType());
        PostResponse postResponse = postOperation.perform(request);
        return ResponseEntity.ok(postResponse);
    }

    @Override
    public List<PostResponse> getAll() {
         return postRepository.findAll().stream().map(postMapper::convert).toList();
    }
}

