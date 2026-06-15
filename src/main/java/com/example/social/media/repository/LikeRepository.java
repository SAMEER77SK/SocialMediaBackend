package com.example.social.media.repository;

import com.example.social.media.model.Likes;
import com.example.social.media.model.Post;
import com.example.social.media.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface LikeRepository extends JpaRepository<Likes, Long> {
    Optional<Likes> findByUserAndPost(User user, Post post);
    Long countByPost(Post post);
    Page<Likes> findByPostId(Long postId, Pageable pageable);
    Boolean existsByUser_IdAndPost_Id(Long userId, Long postId);
}
