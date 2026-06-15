package com.example.social.media.mapper;

import com.example.social.media.model.Likes;
import com.example.social.media.response.LikeResponse;
import com.example.social.media.util.DateTimeFormatterUtil;
import com.example.social.media.validations.Validations;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LikeMapper {
    private final Validations validations;

    public LikeResponse convert(Likes like) {
        return LikeResponse.builder()
                .id(like.getId())
                .postId(like.getPost().getId())
                .userId(like.getUser().getId())
                .firstName(like.getUser().getFirstName())
                .lastName(like.getUser().getLastName())
                .userName(like.getUser().getUserName())
                .profilePicUrl(like.getUser().getProfilePicUrl())
                .likedAt(DateTimeFormatterUtil.formatForFrontend(like.getLikedAt()))
                .build();
    }
}
