package com.example.social.media.repository;

import com.example.social.media.model.CommentLike;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


import java.util.List;
import java.util.Optional;

@Repository
public interface CommentLikeRepository extends JpaRepository<CommentLike,Long> {
    Long countByComment_Id(Long commentId);

    boolean existsByComment_IdAndUser_Id(Long commentId, Long userId);

    void deleteByComment_IdAndUser_Id(Long commentId, Long userId);

    Optional<CommentLike> findByComment_IdAndUser_Id(Long commentId, Long userId);

    Page<CommentLike> findByComment_Id(Long commentId, Pageable pageable);

}
