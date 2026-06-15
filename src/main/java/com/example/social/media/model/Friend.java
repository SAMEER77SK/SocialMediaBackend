package com.example.social.media.model;

import com.example.social.media.util.Status;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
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
        name = "friend",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"user1_id", "user2_id"})
        },
        indexes = {
                @Index(columnList = "user1_id"),
                @Index(columnList = "user2_id")
        }
)
public class Friend {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private Status status; // Default status is PENDING

    @ManyToOne
    @JoinColumn(name = "user1_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private User user1; // The user who sent the friend request

    @ManyToOne
    @JoinColumn(name = "user2_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private User user2; // The user who received the friend request

    @OneToMany(mappedBy = "friend", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Notification> notifications = new ArrayList<>();

    @DateTimeFormat
    @CreationTimestamp
    private LocalDateTime createdAt;
}
