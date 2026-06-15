package com.example.social.media.repository;


import com.example.social.media.model.Group;
import com.example.social.media.model.GroupMember;
import com.example.social.media.model.User;
import com.example.social.media.util.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GroupMemberRepository extends JpaRepository<GroupMember, Long> {

    Boolean existsByGroupIdAndUserId(Long groupId, Long  userId);
    Optional<GroupMember> findByGroupIdAndUserIdAndRole(Long groupId, Long userId, Role role);
    Optional<GroupMember> findByGroupIdAndUserId(Long groupId, Long userId);
    List<GroupMember> findByUserId(Long userId);
    List<GroupMember> findByGroupId(Long groupId);
    Boolean existsByGroupIdAndUserIdAndRole(Long groupId, Long userId, Role role);

}
