package com.example.social.media.repository;


import com.example.social.media.model.GroupJoinRequest;
import com.example.social.media.util.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GroupJoinRequestRepository extends JpaRepository<GroupJoinRequest, Long> {
    boolean existsByGroupIdAndUserIdAndStatus(Long groupId, Long userId, Status status);
}
