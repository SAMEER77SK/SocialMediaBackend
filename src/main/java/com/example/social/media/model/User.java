package com.example.social.media.model;

import com.example.social.media.util.Country;
import com.example.social.media.util.Gender;
import com.example.social.media.util.PrivacySetting;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(
        name = "user",
        indexes = {
                @Index(columnList = "user_name"),
                @Index(columnList = "email"),
                @Index(columnList = "phone_number")
        }
)
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;                // primary key
    @Column(unique = true, nullable = false)
    private String email;              // unique, not null
    @Column(nullable = false)
    private String passwordHash;
    @Column(unique = true)// not null
    private String userName;
    @Column(unique = true)
    private String phoneNumber;
    private String firstName;
    private String lastName;
    private String bio;
    private String profilePicUrl;
    private String coverPicUrl;
    private String location;
    private LocalDate dob;// date of birth
    @Enumerated(EnumType.STRING)
    private Gender gender;
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private PrivacySetting privacySetting;
    @DateTimeFormat
    @CreationTimestamp
    private LocalDateTime signupDate;
    @Enumerated(EnumType.STRING)
    private Country country;
    private Boolean isVerified;


// for cascading
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Post> posts = new ArrayList<>();

    @OneToMany(mappedBy = "user1", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Friend> sentFriendRequests = new ArrayList<>();

    @OneToMany(mappedBy = "user2", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Friend> receivedFriendRequests = new ArrayList<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Notification> notifications = new ArrayList<>();

}
