package com.example.social.media.model;


import com.example.social.media.util.GroupType;
import com.example.social.media.util.JoinPolicy;
import com.example.social.media.util.PostPolicy;
import jakarta.persistence.*;
import jdk.jfr.Enabled;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name="social_group")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Group {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String name;
    private String description;
    @ManyToOne
    @JoinColumn(nullable = false)
    private User createdBy;
    @Enumerated(EnumType.STRING)
    private GroupType groupType;
    @Enumerated(EnumType.STRING)
    private JoinPolicy joinPolicy;
    @Enumerated(EnumType.STRING)
    private PostPolicy postPolicy;
    @CreationTimestamp
    private LocalDateTime createdAt;
    @UpdateTimestamp
    private LocalDateTime updatedAt;
    private String image;

    @OneToMany(mappedBy = "group",cascade = CascadeType.ALL,orphanRemoval = true)
    private List<GroupMember> groupMembers = new ArrayList<>();

    public void addMember(GroupMember member) {
        groupMembers.add(member);
        member.setGroup(this);
    }

}

