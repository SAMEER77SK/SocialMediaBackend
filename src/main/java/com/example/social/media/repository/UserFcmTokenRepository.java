package com.example.social.media.repository;

import com.example.social.media.model.UserFcmToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserFcmTokenRepository extends JpaRepository<UserFcmToken,Long> {

    List<UserFcmToken> findByUserId(Long userId);

    boolean existsByUserIdAndToken(Long userId, String token);

    //void deleteByUserIdAndToken(Long userId, String token);

    void deleteByToken(String token);

}
