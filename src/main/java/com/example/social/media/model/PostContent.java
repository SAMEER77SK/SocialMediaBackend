package com.example.social.media.model;

import com.example.social.media.util.ContentType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(
        name = "post_content",
        indexes = {
                @Index(columnList = "post_id")
        }
)
public class PostContent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Post post; // the associated post

    private String contentData; // URL of the image stored in cloud storage

    @Enumerated(EnumType.STRING)
    private ContentType contentType; // Type of content (e.g., IMAGE, VIDEO)

    private Long position; // Position of the content in the post (for ordering)
}
