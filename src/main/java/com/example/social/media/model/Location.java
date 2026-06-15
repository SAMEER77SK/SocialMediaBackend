package com.example.social.media.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(
        indexes = {
                @Index(columnList = "city"),
                @Index(columnList = "user_id")  // speeds up JOIN on l.user
        }
)
public class Location {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String country;
    private String state;
    private String city;
    private Double latitude;
    private Double longitude;
    private String ip;
    @OneToOne
    @OnDelete(action = OnDeleteAction.CASCADE)
    private User user;
}
