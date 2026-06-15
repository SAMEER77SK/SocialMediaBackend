package com.example.social.media.mapper;

import com.example.social.media.model.Group;
import com.example.social.media.model.GroupPost;
import com.example.social.media.model.Post;
import com.example.social.media.model.User;
import com.example.social.media.response.GroupPostResponse;
import com.example.social.media.util.Status;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GroupPostMapper {

    private final PostMapper postMapper;

    public GroupPost toGroupPost(Group group, Post post, User user,Status status) {

        return GroupPost.builder()
                .group(group)
                .post(post)
                .user(user)
                .status(status)
                .build();
    }

    public GroupPostResponse toGroupPostResponse(GroupPost groupPost) {

        return GroupPostResponse.builder()
                .userName(groupPost.getUser().getUserName())
                .userId(groupPost.getUser().getId())
                .groupId(groupPost.getGroup().getId())
                .profilePicture(groupPost.getUser().getProfilePicUrl())
                .post(postMapper.convert(groupPost.getPost()))
                .sentAt(groupPost.getCreatedAt())
                .build();
    }
}
