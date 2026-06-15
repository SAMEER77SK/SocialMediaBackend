package com.example.social.media.factories.post;

import com.example.social.media.authentication.JwtUtil;
import com.example.social.media.mapper.PostMapper;
import com.example.social.media.mapper.UserMapper;
import com.example.social.media.model.Post;
import com.example.social.media.model.User;
import com.example.social.media.redis.KeyCreationService;
import com.example.social.media.redis.PostCacheService;
import com.example.social.media.repository.*;
import com.example.social.media.request.PostRequest;
import com.example.social.media.response.PostCountResponse;
import com.example.social.media.response.PostResponse;
import com.example.social.media.util.PrivacySetting;
import com.example.social.media.util.RequestType;
import com.example.social.media.util.Status;
import com.example.social.media.util.Visibility;
import com.example.social.media.validations.Validations;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class FetchAllPostsByUser implements PostOperation {
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final PostMapper postMapper;
    private final UserMapper userMapper;
    private final Validations validations;
    private final RedisTemplate<String, PostResponse> redisTemplate;
    private final PostCacheService postCacheService;

    @Override
    public RequestType getRequestType() {
        return RequestType.FETCH_ALL_POSTS_BY_USER;
    }

    @Override
    public PostResponse perform(PostRequest request) {
        log.info("PostRequest received: userId={}, page={}, size={}",
                request.getUserId(),
                request.getPaginationRequest().getPageNumber(),
                request.getPaginationRequest().getPageSize()
        );


        log.info("FetchAllPostsByUser operation is being performed for request: {}", request);

        //current logged in user
        User currentUser = JwtUtil.getCurrentUser();

        // Implementation for fetching all posts by a user
        String key = KeyCreationService.createPostsByUserKey(request.getUserId(),request.getPaginationRequest().getPageNumber(),request.getPaginationRequest().getPageSize());// create key for caching

        // Try to get posts from Redis cache
        PostResponse postResponse = postCacheService.getPostFromRedis(key);
        if (postResponse != null) {
            log.info("Posts by userId: {} fetched from cache", request.getUserId());
            postResponse.getPosts().stream().map(post -> {
                // Update like and comment counts and isLiked status
                PostCountResponse postStats = postRepository.fetchPostStats(post.getId(), currentUser.getId());
                post.setLikes(postStats.likeCount());
                post.setComments(postStats.commentCount());
                post.setIsLiked(postStats.isLiked());
                return post;
            }).toList();
            return postResponse;
        }

        List<PostResponse> postResponses = new ArrayList<>();
        Page<Post> page;

        // user whose posts are to be fetched
        User user = validations.getUserFromDataBase(request.getUserId());// ensure user exists

        Pageable pageable = validations.createPageable(request.getPaginationRequest());


        // checking if both users are friends if the account is private
        String friendStatus = validations.getFriendStatus(currentUser.getId(), user.getId());
        if (currentUser.getId().equals(user.getId())){
            // If the current user is the same as the user whose posts are being fetched, return all posts
            log.info("Current user is the same as the user whose posts are being fetched. Fetching all posts.");
            page = postRepository.findByUser_id(user.getId(), pageable);
            List<String> list = page.getContent().stream().map(x -> x.getText()).toList();
            log.info("Fetched posts: {}", list);
            for (Post post : page.getContent()) {
                PostResponse convert = postMapper.convert(post);
                postResponses.add(convert);
            }
        }else {

            // If the user's account is private, check if they are friends
            if (user.getPrivacySetting() == PrivacySetting.PRIVATE) {
                if (friendStatus.equals(Status.FRIEND.toString())) {
                    // They are friends, can view posts
                    log.info("Users with ids: {} and {} are friends. Proceeding to fetch posts.", currentUser.getId(), user.getId());
                    page = postRepository.findByUser_id(user.getId(), pageable);
                    for (Post post : page.getContent()) {
                        PostResponse convert = postMapper.convert(post);
                        postResponses.add(convert);
                    }

                } else {
                    log.error("Cannot fetch posts. User with id: {} has a PRIVATE account and is not friends with current user", request.getUserId());
                    throw new RuntimeException("Cannot fetch posts. User has a PRIVATE account and is not friends with you");
                }
            } else {
                if (friendStatus.equals(Status.FRIEND.toString())) {
                    // They are friends, can view posts
                    log.info("Users with ids: {} and {} are friends. Proceeding to fetch posts.", currentUser.getId(), user.getId());
                    page = postRepository.findByUser_id(user.getId(), pageable);
                    for (Post post : page.getContent()) {
                        PostResponse convert = postMapper.convert(post);
                        postResponses.add(convert);
                    }

                } else {
                    // Not friends, can only view PUBLIC posts
                    log.info("Users with ids: {} and {} are not friends. Fetching only PUBLIC posts.", currentUser.getId(), user.getId());
                    page = postRepository.findByUser_idAndVisibility(user.getId(), Visibility.ALL, pageable);
                    for (Post post : page.getContent()) {
                        PostResponse convert = postMapper.convert(post);
                        postResponses.add(convert);
                    }
                }
            }
        }
        log.info("Fetched {} posts for user with id: {}", postResponses.size(), request.getUserId());

        PostResponse response = PostResponse.builder()
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .posts(postResponses)
                .message("Fetched all posts by user successfully")
                .build();

        // Store the posts in Redis cache for future requests
        postCacheService.addPostToRedis(response,key);
        return response;
    }

}
