package com.example.social.media.factories.post;

import com.example.social.media.authentication.JwtUtil;
import com.example.social.media.mapper.PostMapper;
import com.example.social.media.model.Friend;
import com.example.social.media.model.Post;
import com.example.social.media.repository.FriendRepository;
import com.example.social.media.repository.PostRepository;
import com.example.social.media.request.PostRequest;
import com.example.social.media.response.PostResponse;
import com.example.social.media.util.RequestType;
import com.example.social.media.util.Status;
import com.example.social.media.validations.Validations;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class Feed implements PostOperation {
    private final PostRepository postRepository;
    private final PostMapper postMapper;
    private final Validations validations;
    private final FriendRepository friendRepository;

    @Override
    public RequestType getRequestType() {
        return RequestType.FEED;
    }

    @Override
    public PostResponse perform(PostRequest request) {
        log.info("Feed operation is being performed for request: {}", request);
        // Implementation for fetching feed posts

        Pageable pageable = validations.createPageable(request.getPaginationRequest());

//        List<Post> allFriendsPosts = postRepository.findAllFriendsPosts(JwtUtil.getCurrentUserId());
//        List<PostResponse> list = allFriendsPosts.stream().map(postMapper::convert).collect(Collectors.toList());
//
//        list.forEach(System.out::println);
//
//        List<Post> allNonFriendPosts = postRepository.findPublicAndPendingFriendPosts(JwtUtil.getCurrentUserId());
//        List<PostResponse> nonFriendPostResponses = allNonFriendPosts.stream().map(postMapper::convert).toList();
//
//        nonFriendPostResponses.forEach(System.out::println);
//
//        list.addAll(nonFriendPostResponses);

        Page<Post> page = postRepository.findUserFeed(JwtUtil.getCurrentUserId(), pageable);

        List<PostResponse> feed = page.getContent().stream().map(post ->
        {
            PostResponse convert = postMapper.convert(post);

            return convert;
        }).toList();
        log.info("Fetched {} posts", feed.size());
        log.info("no of pages: {}", page.getTotalPages());
        log.info("total elements: {}", page.getTotalElements());


        return PostResponse.builder()
                .posts(feed)
                .message("feed fetched successfully for " + JwtUtil.getCurrentUser().getUserName())
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages()).build();
    }
}
