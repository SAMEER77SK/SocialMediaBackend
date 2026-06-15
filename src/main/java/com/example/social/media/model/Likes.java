package com.example.social.media.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(
        name = "likes",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "post_id"}),
        indexes = {
                @Index(columnList = "user_id"),
                @Index(columnList = "post_id")
        }
)
public class Likes {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @OnDelete(action = OnDeleteAction.CASCADE)
    private User user; // ID of the user who liked the post
    @ManyToOne
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Post post; // ID of the post that was liked
    @DateTimeFormat
    @CreationTimestamp
    private LocalDateTime likedAt; // Timestamp of when the like occurred






}
