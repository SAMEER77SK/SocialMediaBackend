package com.example.social.media.validations;

import com.example.social.media.authentication.JwtUtil;
import com.example.social.media.exceptionalHandling.ResourceNotFoundException;
import com.example.social.media.model.*;
import com.example.social.media.repository.*;
import com.example.social.media.request.PaginationRequest;
import com.example.social.media.util.Status;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class Validations {
    private final UserRepository userRepository;
    private final CommentLikeRepository commentLikeRepository;
    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final FriendRepository friendRepository;
    private final GroupRepository groupRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final GroupPostRepository groupPostRepository;

//pagination validations
    public Pageable createPageable(PaginationRequest request) {

        int pageNumber = request.getPageNumber();
        int pageSize = request.getPageSize();
        String sortBy = request.getSortBy();
        String sortDir = request.getSortDir();
        if (sortBy == null || sortBy.isEmpty() ||
                sortDir == null || sortDir.isEmpty()) {
        return PageRequest.of(pageNumber, pageSize);
        }else {
        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        return PageRequest.of(pageNumber, pageSize, sort);
    }
    }

    ///user validations
    public User getUserFromDataBase(Long userId){
        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                            log.error("User not found with id: {}", userId);
                            return new ResourceNotFoundException("User not found with id: " + userId);
                        }
                );
        log.info("User found: {}", user.getId());
        return user;
    }

    ///post validations
    public Post getPostFromDataBase(Long postId){
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> {
                            log.error("Post not found with id: {}", postId);
                            return new ResourceNotFoundException("Post not found with id: " + postId);
                        }
                );
        log.info("Post found: {}", post.getId());
        return post;
    }


    ///commentLike validations
    public CommentLike getCommentLikeFromDataBase(Long id){
        return commentLikeRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("CommentLike not found with id: {}", id);
                    return new ResourceNotFoundException("CommentLike not found with id: " + id);
                        }
                );
    }

    public Long countCommentLikes(Long commentId){
        return commentLikeRepository.countByComment_Id(commentId);
    }

    public boolean isCommentLikedByUser(Long commentId, Long userId){
        return commentLikeRepository.existsByComment_IdAndUser_Id(commentId, userId);
    }

    ///comment validations
    public Comment getCommentFromDataBase(Long id){
        return commentRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Comment not found with id: {}", id);
                    return new ResourceNotFoundException("Comment not found with id: " + id);
                        }
                );
    }

    public Long countReplies(Long commentId){
       return commentRepository.countReplies(commentId);
    }


    ///friend validations
    public Long getFriendIdIfExists(Long userId){

        Long currentUserId = JwtUtil.getCurrentUserId();

        Optional<Friend> friendBetweenUsers = friendRepository.findFriendRelation(currentUserId, userId);
        if (friendBetweenUsers.isPresent()) {
            return friendBetweenUsers.get().getId();
        }

        return 0L;
    }

    public String getFriendStatus(Long currentUserId, Long targetUserId) {

        if (currentUserId == null || currentUserId.equals(targetUserId)) {
            return "";
        }

        return friendRepository
                .findFriendRelation(currentUserId, targetUserId)
                .map(friend -> friend.getStatus().name())
                .orElse("");
    }
    public Group getGroupById(Long groupId){
        log.info("Fetching group with id: {}",groupId);
        Group group = groupRepository.findById(groupId)
                .orElseThrow(()->{
                    log.error("Group not found with id: {}",groupId);
                    return new RuntimeException("Group with id " + groupId + "not found");
                });
        log.info("Group fetched successfully with id: {}",groupId);
        return group;
    }
    public void isGroupMember(Long groupId, Long userId){
        boolean isMember = groupMemberRepository.existsByGroupIdAndUserId(groupId, userId);
        if (!isMember) {
            throw new RuntimeException("User is not member with id: " + userId);
        }
    }


    public GroupPost getGroupPostById(Long id) {
        return groupPostRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Group post not found"));
    }

}
