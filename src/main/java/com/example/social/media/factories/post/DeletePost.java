package com.example.social.media.factories.post;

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
public class DeletePost implements PostOperation {
    private final PostRepository postRepository;
    private final RedisTemplate<String, PostResponse> redisTemplate;
    private final PostCacheService postCacheService;
    @Override
    public RequestType getRequestType() {
        return RequestType.DELETE;
    }

    @Override
    public PostResponse perform(PostRequest request) {
        log.info("DeletePost operation is being performed for request: {}", request);
        // Implementation for deleting a post by ID

        Post post = postRepository.findById(request.getId())
                .orElseThrow(() -> {
                    log.error("Post with id: {} not found", request.getId());
                    return new RuntimeException("Post not found");
                });

        String key = KeyCreationService.createPostKey(post.getId());

        postRepository.delete(post);

        //delete from cache if exists
        try {
            Boolean deleted = redisTemplate.delete(key);
            if (deleted != null && deleted) {
                log.info("Post with id: {} deleted from cache", request.getId());
            } else {
                log.info("Post with id: {} not found in cache", request.getId());
            }
        } catch (Exception e) {
            log.error("Unexpected Redis error while deleting post with id: {}", request.getId(), e);
        }

        postCacheService.evictPostsByUser(post.getUser().getId());

        return PostResponse.builder().message("post deleted successfully").build();
    }

}
