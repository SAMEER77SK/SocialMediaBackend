package com.example.social.media.mapper;

import com.example.social.media.model.PostContent;
import com.example.social.media.response.PostContentResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PostContentMapper {
    public static PostContentResponse convert(PostContent postContent) {
        PostContentResponse build = PostContentResponse.builder()
                .id(postContent.getId())
                .post(postContent.getPost().getId())
//                .contentData(postContent.getContentData())
                .contentType(postContent.getContentType())
                .position(postContent.getPosition())
                .build();
        //setting content data

            if (postContent.getContentData().startsWith("/uploads/")){
                build.setContentData(postContent.getContentData().substring("/uploads/".length()));
            }else {
                build.setContentData(postContent.getContentData());
            }
        return build;
    }
}
