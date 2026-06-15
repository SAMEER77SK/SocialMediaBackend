package com.example.social.media.repository;

import com.example.social.media.model.Comment;
import com.example.social.media.model.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface CommentRepository extends JpaRepository<Comment,Long> {
//    Page<Comment> findByPost_id(Long id, Pageable pageable);
    Long countByPost(Post post);

    @Query("""
        SELECT COUNT(c)
        FROM Comment c
        WHERE c.parentComment.id = :commentId
    """)
    long countReplies(@Param("commentId") Long commentId);

    @Query("""
        SELECT c
        FROM Comment c
        WHERE c.parentComment.id = :commentId
        ORDER BY c.createdAt ASC
    """)
    Page<Comment> findReplies(
            @Param("commentId") Long commentId,
            Pageable pageable
    );

    @Query("""
    SELECT c
    FROM Comment c
    WHERE c.post.id = :postId
      AND c.parentComment IS NULL
    ORDER BY c.createdAt DESC
""")
    Page<Comment> findCommentsByPost(
            @Param("postId") Long postId,
            Pageable pageable
    );
}
