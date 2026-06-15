package com.example.social.media.response;

import com.example.social.media.model.Post;
import com.example.social.media.util.ContentType;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PostContentResponse {
    private Long id;

    private Long post; // the associated post

    private String contentData; // URL of the image stored in cloud storage

    private ContentType contentType; // Type of content (e.g., IMAGE, VIDEO)

    private Long position;

}
