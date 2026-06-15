package com.example.social.media.repository;

import com.example.social.media.model.Post;
import com.example.social.media.model.User;
import com.example.social.media.response.PostCountResponse;
import com.example.social.media.util.PrivacySetting;
import com.example.social.media.util.Visibility;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {
    List<Post> findByUser(User user);
    Page<Post> findByUser_id(Long userId, Pageable pageable);
    Page<Post> findByUser_idAndVisibility(Long id, Visibility visibility, Pageable pageable);

    @Query("""
    SELECT p FROM Post p
    WHERE 
        p.user.id IN (
            SELECT 
                CASE 
                    WHEN f.user1.id = :userId THEN f.user2.id
                    ELSE f.user1.id
                END
            FROM Friend f
            WHERE 
                (f.user1.id = :userId OR f.user2.id = :userId)
                AND f.status = 'FRIEND'
        )
    ORDER BY p.createdAt DESC
""")
    List<Post> findAllFriendsPosts(@Param("userId") Long userId/*, Pageable pageable*/);


    @Query("""
    SELECT p FROM Post p
    WHERE p.visibility = 'ALL'
    AND (
        (p.user.privacySetting = 'PUBLIC' AND p.user.id NOT IN (
            SELECT CASE
                WHEN f.user1.id = :userId THEN f.user2.id
                ELSE f.user1.id
            END
            FROM Friend f
            WHERE (f.user1.id = :userId OR f.user2.id = :userId)
        ))

        OR
        (p.user.privacySetting = 'PUBLIC' AND p.user.id IN (
            SELECT CASE
                WHEN f.user1.id = :userId THEN f.user2.id
                ELSE f.user1.id
            END
            FROM Friend f
            WHERE (f.user1.id = :userId OR f.user2.id = :userId)
            AND f.status = 'PENDING'
        ))
    )
    ORDER BY p.createdAt DESC
""")
    List<Post> findPublicAndPendingFriendPosts(@Param("userId") Long userId);


    @Query("""
    SELECT p FROM Post p
    WHERE
        p.user.id IN (
            SELECT 
                CASE 
                    WHEN f.user1.id = :userId THEN f.user2.id
                    ELSE f.user1.id
                END
            FROM Friend f
            WHERE 
                (f.user1.id = :userId OR f.user2.id = :userId)
                AND f.status = 'FRIEND'
        )

        OR

        (
            p.visibility = 'ALL'
            AND p.user.privacySetting = 'PUBLIC'
            AND p.user.id NOT IN (
                SELECT 
                    CASE 
                        WHEN f.user1.id = :userId THEN f.user2.id
                        ELSE f.user1.id
                    END
                FROM Friend f
                WHERE (f.user1.id = :userId OR f.user2.id = :userId)
                AND f.status = 'FRIEND'
            )
        )
    ORDER BY p.createdAt DESC
""")
    Page<Post> findUserFeed(Long userId, Pageable pageable);

    @Query("""
SELECT new com.example.social.media.response.PostCountResponse(
    COUNT(DISTINCT l.id),
    COUNT(DISTINCT c.id),
    CASE 
        WHEN COUNT(ul.id) > 0 THEN true 
        ELSE false 
    END
)
FROM Post p
LEFT JOIN Likes l ON l.post.id = p.id
LEFT JOIN Comment c ON c.post.id = p.id
LEFT JOIN Likes ul 
    ON ul.post.id = p.id 
    AND ul.user.id = :userId
WHERE p.id = :postId
""")
    PostCountResponse fetchPostStats(
            @Param("postId") Long postId,
            @Param("userId") Long userId
    );


}

