package com.example.social.media.request;

import com.example.social.media.util.ContentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PostContentRequest {
    private MultipartFile contentData; // URL of the image stored in cloud storage

    private ContentType contentType; // Type of content (e.g., IMAGE, VIDEO)

    private Long position; // Position of the content in the post (for ordering)

}
