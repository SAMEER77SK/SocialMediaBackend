package com.example.social.media.factories.post;

import com.example.social.media.mapper.PostMapper;
import com.example.social.media.model.Post;
import com.example.social.media.redis.KeyCreationService;
import com.example.social.media.redis.PostCacheService;
import com.example.social.media.repository.PostRepository;
import com.example.social.media.request.PostRequest;
import com.example.social.media.response.PostResponse;
import com.example.social.media.util.RequestType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class UpdatePost implements PostOperation {
    private final PostRepository postRepository;
    private final RedisTemplate<String, PostResponse> redisTemplate;
    private final PostCacheService postCacheService;
    private final PostMapper postMapper;

    @Override
    public RequestType getRequestType() {
        return RequestType.UPDATE;
    }

    @Override
    public PostResponse perform(PostRequest request) {
        log.info("UpdatePost operation is being performed for request: {}", request);
        // Implementation for updating a post by ID

        Post post = postRepository.findById(request.getId())
                .orElseThrow(() -> {
                    log.error("Post with id: {} not found", request.getId());
                    return new RuntimeException("Post not found");
                });
        if (request.getVisibility()!= null) {
            post.setVisibility(request.getVisibility());
        }
        if (request.getText()!= null) {
            post.setText(request.getText());
        }
        Post save = postRepository.save(post);
        log.info("Post with id: {} updated successfully", request.getId());

        // Update the post cache in Redis
        String postKey = KeyCreationService.createPostKey(request.getId());

        PostResponse convert = postMapper.convert(save);
        postCacheService.addPostToRedis(convert,postKey);
            log.info("Post cache updated for postId: {}", request.getId());

        // Evict all posts by user cache to maintain consistency
        postCacheService.evictPostsByUser(post.getUser().getId());

        return PostResponse.builder().message("post updated successfully").build();
    }

}
