package com.example.social.media.repository;

import com.example.social.media.model.Friend;
import com.example.social.media.model.User;
import com.example.social.media.util.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FriendRepository extends JpaRepository<Friend, Long> {
    // Finds all pending friend requests where given user2Id is the recipient
    @Query("SELECT f FROM Friend f WHERE f.status = 'PENDING' AND f.user2.id = :user2Id")
    List<Friend> findPendingByUser2Id(Long user2Id);

    // Fetch all friends where userId is either user1 or user2 AND status is FRIEND
    @Query("SELECT f FROM Friend f " +
            "WHERE (f.user1.id = :userId OR f.user2.id = :userId) " +
            "AND f.status = 'FRIEND'")
    List<Friend> findFriendsByUserId(Long userId);

    //getting the count of friends
    @Query("SELECT COUNT(f) FROM Friend f " +
            "WHERE (f.user1.id = :userId OR f.user2.id = :userId) " +
            "AND f.status = 'FRIEND'")
    long countFriendsByUserId(Long userId);

    boolean existsByUser1AndUser2(User user1, User user2);

    @Query("""
        SELECT 
            CASE 
                WHEN f.user1.id = :userId THEN f.user2.id 
                ELSE f.user1.id 
            END
        FROM Friend f
        WHERE f.user1.id = :userId OR f.user2.id = :userId
    """)
    List<Long> findConnectedUserIds(Long userId);

    @Query("""
        SELECT f FROM Friend f
        WHERE
        (
            (f.user1.id = :userId1 AND f.user2.id = :userId2)
            OR
            (f.user1.id = :userId2 AND f.user2.id = :userId1)
        )
        AND f.status = :status
    """)
    Optional<Friend> findFriendBetweenUsers(
            @Param("userId1") Long userId1,
            @Param("userId2") Long userId2,
            @Param("status") Status status
    );

    @Query("""
    SELECT f FROM Friend f
    WHERE (
        (f.user1.id = :u1 AND f.user2.id = :u2)
        OR
        (f.user1.id = :u2 AND f.user2.id = :u1)
    )
""")
    Optional<Friend> findFriendRelation(Long u1, Long u2);


}
