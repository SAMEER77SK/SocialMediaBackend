package com.example.social.media.repository;

import com.example.social.media.model.GroupPost;
import com.example.social.media.util.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GroupPostRepository extends JpaRepository<GroupPost,Long> {
    List<GroupPost> findByGroupIdAndStatusOrderByCreatedAtDesc(
            Long groupId,
            Status status
    );

}
