package com.example.social.media.model;

import com.example.social.media.util.NotificationType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.hibernate.annotations.Type;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(
        name = "notification",
        indexes = {
                @Index(columnList = "user_id"),
                @Index(columnList = "createdAt")
        }
)
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @OnDelete(action = OnDeleteAction.CASCADE)
    private User user;

    @ManyToOne
    @OnDelete(action = OnDeleteAction.CASCADE)
    private User actionPerformer;

    @Enumerated(EnumType.STRING)
    private NotificationType notificationType;

    private String notificationContent;

    @ManyToOne
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Friend friend;


    private Boolean isAccepted;

    @DateTimeFormat
    @CreationTimestamp
    private LocalDateTime createdAt;

    @ManyToOne
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "post_id")
    private Post post;


}
