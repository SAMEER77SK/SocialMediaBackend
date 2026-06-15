package com.example.social.media.repository;

import com.example.social.media.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User,Long> {
    Optional<User> findByUserName(String username);
    Optional<User> findByEmail(String email);
    Optional<User> findByPhoneNumber(String phoneNumber);

    @Query("""
    SELECT u 
    FROM User u 
    JOIN Location l ON l.user = u 
    WHERE l.city = :city 
    AND u.id <> :currentUserId
    AND u.id NOT IN (
        SELECT 
            CASE 
                WHEN f.user1.id = :currentUserId THEN f.user2.id
                ELSE f.user1.id 
            END
        FROM Friend f
        WHERE f.user1.id = :currentUserId OR f.user2.id = :currentUserId
    )
""")
    List<User> findUsersInSameCityExcludingAllRelations(
            @Param("city") String city,
            @Param("currentUserId") Long currentUserId
    );

    Page<User> findByUserNameStartingWithIgnoreCase(String prefix, Pageable pageable);

    @Query(
            value = """
        SELECT u.*
        FROM `user` u
        JOIN (
            SELECT 
                CASE 
                    WHEN sender_id = :userId THEN receiver_id
                    ELSE sender_id
                END AS chat_user_id,
                MAX(timestamp) AS last_message_time
            FROM chat_message
            WHERE sender_id = :userId OR receiver_id = :userId
            GROUP BY chat_user_id
            ORDER BY last_message_time DESC
        ) cm ON cm.chat_user_id = u.id
        """,
            countQuery = """
        SELECT COUNT(*)
        FROM (
            SELECT 
                CASE 
                    WHEN sender_id = :userId THEN receiver_id
                    ELSE sender_id
                END AS chat_user_id
            FROM chat_message
            WHERE sender_id = :userId OR receiver_id = :userId
            GROUP BY chat_user_id
        ) AS sub
        """,
            nativeQuery = true
    )
    Page<User> findChatUsersOrdered(@Param("userId") Long userId, Pageable pageable);



}
