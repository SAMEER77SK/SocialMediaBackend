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
        name = "chat_message",
        indexes = {
                @Index(columnList = "sender_id"),
                @Index(columnList = "receiver_id"),
                @Index(columnList = "timestamp"),
                @Index(columnList = "read_at")
        }
)
public class ChatMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "sender_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private User sender;

    @ManyToOne
    @JoinColumn(name = "receiver_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private User receiver;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @DateTimeFormat
    @CreationTimestamp
    private LocalDateTime timestamp;

    // NULL = unread
    private LocalDateTime readAt;
}

