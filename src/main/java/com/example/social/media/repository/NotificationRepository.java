package com.example.social.media.repository;

import com.example.social.media.model.Friend;
import com.example.social.media.model.Notification;
import com.example.social.media.model.User;
import com.example.social.media.util.NotificationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationRepository extends JpaRepository<Notification,Long> {
    Page<Notification> findByUser(User user, Pageable pageable);
    //    Optional<User> findByUserName(String username);
//    Optional<User> findByEmail(String email);
//    Optional<User> findByPhoneNumber(String phoneNumber);
    Optional<Notification> findByFriendAndNotificationType(Friend friend, NotificationType notificationType);

}
