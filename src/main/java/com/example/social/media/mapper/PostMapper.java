package com.example.social.media.mapper;

import com.example.social.media.authentication.JwtUtil;
import com.example.social.media.model.Post;
import com.example.social.media.model.PostContent;
import com.example.social.media.repository.CommentRepository;
import com.example.social.media.repository.LikeRepository;
import com.example.social.media.repository.PostContentRepository;
import com.example.social.media.repository.PostRepository;
import com.example.social.media.response.PostContentResponse;
import com.example.social.media.response.PostCountResponse;
import com.example.social.media.response.PostResponse;
import com.example.social.media.util.DateTimeFormatterUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PostMapper {
    private final LikeRepository likeRepository;
    private final CommentRepository commentRepository;
    private final PostContentRepository postContentRepository;
    private final PostRepository postRepository;
    public PostResponse convert(Post post) {

        List<PostContent> postContents = postContentRepository.findByPost(post);
        List<PostContentResponse> postContentResponses = postContents.stream().map(PostContentMapper::convert).toList();
        PostCountResponse postCountResponse = postRepository.fetchPostStats(post.getId(), JwtUtil.getCurrentUserId());// Preload likes and comments count and isLiked status

        return PostResponse.builder()
                .id(post.getId())
                .user(post.getUser().getId())
                .username(post.getUser().getUserName())
                .firstName(Optional.ofNullable(post.getUser().getFirstName()).orElse(""))
                .lastName(Optional.ofNullable(post.getUser().getLastName()).orElse(""))
                .profilePicture(Optional.ofNullable(post.getUser().getProfilePicUrl()).orElse(""))
                .text(post.getText())
                .postContents(postContentResponses)
                .createdAt(post.getCreatedAt())
                .visibility(post.getVisibility())
                .isLiked(postCountResponse.isLiked())
                .likes(postCountResponse.likeCount())
                .comments(postCountResponse.commentCount())
                .timeStamp(DateTimeFormatterUtil.formatForFrontend(post.getCreatedAt()))
                .build();
    }
}
