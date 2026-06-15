package com.example.social.media.factories.post;

import com.example.social.media.authentication.JwtUtil;
import com.example.social.media.fileManipulation.FileStorageService;
import com.example.social.media.mapper.PostMapper;
import com.example.social.media.model.Post;
import com.example.social.media.model.PostContent;
import com.example.social.media.model.User;
import com.example.social.media.redis.KeyCreationService;
import com.example.social.media.redis.PostCacheService;
import com.example.social.media.repository.PostContentRepository;
import com.example.social.media.repository.PostRepository;
import com.example.social.media.repository.UserRepository;
import com.example.social.media.request.PostRequest;
import com.example.social.media.response.PostResponse;
import com.example.social.media.util.PrivacySetting;
import com.example.social.media.util.RequestType;
import com.example.social.media.util.Visibility;
import com.example.social.media.validations.Validations;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class CreatePost implements PostOperation {
    private final PostRepository postRepository;
    private final PostContentRepository postContentRepository;
    private final FileStorageService fileStorageService;
    private final PostMapper postMapper;
    private final PostCacheService postCacheService;
    private final RedisTemplate<String, PostResponse> redisTemplate;
    private final Validations validations;

    @Override
    public RequestType getRequestType() {
        return RequestType.CREATE;
    }

    @Override
    public PostResponse perform(PostRequest request) {
        // Logic to create a post
        User currentUser = JwtUtil.getCurrentUser();

//        User currentUser = validations.getUserFromDataBase(request.getUserId());//temporary

        Post post = Post.builder()
                .text(request.getText())
                .user(currentUser)
                .build();
        if (currentUser.getPrivacySetting()== PrivacySetting.PRIVATE) {
            post.setVisibility(Visibility.FRIENDS);
        } else {
            post.setVisibility(request.getVisibility());
        }
        Post save = postRepository.save(post);

        if (request.getPostContents() != null && !request.getPostContents().isEmpty()) {
            request.getPostContents().forEach(postContentRequest -> {
                String file = fileStorageService.storeFile(postContentRequest.getContentData());
                postContentRepository.save(
                        PostContent.builder()
                                .post(post)
                                .contentType(postContentRequest.getContentType())
                                .contentData(file)
                                .position(postContentRequest.getPosition())
                                .build()
                );
            });

        }

        // Add the newly created post to Redis cache
        String postKey = KeyCreationService.createPostKey(save.getId());
        PostResponse postResponse = postMapper.convert(save);
        postCacheService.addPostToRedis(postResponse, postKey);

        // Evict cached list of posts by the user to maintain consistency
        postCacheService.evictPostsByUser(currentUser.getId());

        return PostResponse.builder()
                .message("Post created successfully by " + currentUser.getUserName())
                .build();
    }
}
