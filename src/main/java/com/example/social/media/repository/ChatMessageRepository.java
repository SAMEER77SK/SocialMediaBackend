package com.example.social.media.repository;

import com.example.social.media.model.ChatMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    // Get all messages between two users (for chat history)
//    List<ChatMessage> findBySenderIdAndReceiverIdOrReceiverIdAndSenderId(
//            Long senderId, Long receiverId, Long receiverId2, Long senderId2);
//    List<ChatMessage> findBySender_IdAndReceiver_Id(Long senderId, Long receiverId);

    @Query("""
        SELECT m FROM ChatMessage m
        WHERE (m.sender.id = :senderId AND m.receiver.id = :receiverId)
           OR (m.sender.id = :receiverId AND m.receiver.id = :senderId)
        ORDER BY m.timestamp DESC
        """)
    Page<ChatMessage> findBySenderIdAndReceiverId(Long senderId, Long receiverId, Pageable pageable);

    @Query("""
        SELECT m FROM ChatMessage m
        WHERE (m.sender.id = :user1 AND m.receiver.id = :user2)
           OR (m.sender.id = :user2 AND m.receiver.id = :user1)
        ORDER BY m.timestamp DESC
        """)
    Page<ChatMessage> findLatestMessageBetween(Long user1, Long user2 ,Pageable pageable);

 //unread count
    @Query("""
SELECT COUNT(m)
FROM ChatMessage m
WHERE m.receiver.id = :userId
AND m.sender.id = :otherUserId
AND m.readAt IS NULL
""")
    Long countUnreadFromUser(Long userId, Long otherUserId);

//setting unread count
    @Modifying
    @Query("""
UPDATE ChatMessage m
SET m.readAt = :now
WHERE m.receiver.id = :userId
AND m.sender.id = :otherUserId
AND m.readAt IS NULL
""")
    int markMessagesAsRead(Long userId, Long otherUserId, LocalDateTime now);


}
