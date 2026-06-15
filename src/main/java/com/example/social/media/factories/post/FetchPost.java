package com.example.social.media.factories.post;

import com.example.social.media.mapper.PostContentMapper;
import com.example.social.media.mapper.PostMapper;
import com.example.social.media.model.Post;
import com.example.social.media.model.PostContent;
import com.example.social.media.redis.KeyCreationService;
import com.example.social.media.redis.PostCacheService;
import com.example.social.media.repository.CommentRepository;
import com.example.social.media.repository.LikeRepository;
import com.example.social.media.repository.PostContentRepository;
import com.example.social.media.repository.PostRepository;
import com.example.social.media.request.PostRequest;
import com.example.social.media.response.PostContentResponse;
import com.example.social.media.response.PostResponse;
import com.example.social.media.util.RequestType;
import com.example.social.media.validations.Validations;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class FetchPost implements PostOperation{
    private final PostCacheService postCacheService;
    private final Validations validations;
    private final PostMapper postMapper;

    @Override
    public RequestType getRequestType() {
        return RequestType.FETCH;
    }

    @Override
    public PostResponse perform(PostRequest request) {
        String postKey = KeyCreationService.createPostKey(request.getId());
        PostResponse postFromRedis = postCacheService.getPostFromRedis(postKey);

        // If not found in cache, fetch from database
        Post post = validations.getPostFromDataBase(request.getId());// Ensure post exists
        PostResponse convert = postMapper.convert(post);

        // Store the post details in Redis cache for future requests
        postCacheService.addPostToRedis(convert,postKey);




        return convert;
    }


}
