package com.example.social.media.factories.user;

import com.example.social.media.authentication.JwtUtil;
import com.example.social.media.mapper.ChatMessageMapper;
import com.example.social.media.mapper.GroupMapper;
import com.example.social.media.mapper.UserMapper;
import com.example.social.media.model.ChatMessage;
import com.example.social.media.model.GroupMember;
import com.example.social.media.model.User;
import com.example.social.media.repository.ChatMessageRepository;
import com.example.social.media.repository.GroupMemberRepository;
import com.example.social.media.repository.UserRepository;
import com.example.social.media.request.UserRequest;
import com.example.social.media.response.GroupResponse;
import com.example.social.media.response.UserResponse;
import com.example.social.media.util.RequestType;
import com.example.social.media.validations.Validations;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class FetchUsersForChat implements UserOperation {
    private final UserRepository userRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final Validations validations;
    private final UserMapper userMapper;
    private final ChatMessageMapper chatMessageMapper;
    private final GroupMemberRepository groupMemberRepository;
    private final GroupMapper groupMapper;

    @Override
    public RequestType getRequestType() {
        return RequestType.USERS_FOR_CHAT;
    }

    @Override
    public UserResponse perform(UserRequest request) {
        User currentUser = JwtUtil.getCurrentUser();

        Pageable pageable = validations.createPageable(request.getPaginationRequest());
        log.info("Fetching users for chat excluding userId: {}", currentUser.getId());

        Page<User> page = userRepository.findChatUsersOrdered(currentUser.getId(), pageable);
        log.info("Fetched {} users for chat", page.getNumberOfElements());

        List<UserResponse> chattedUsers = page.getContent().stream().map(user->{
                    UserResponse convert = userMapper.convert(user);
                    ChatMessage chatMessage= chatMessageRepository.findLatestMessageBetween(currentUser.getId(), user.getId(), PageRequest.of(0,1)).getContent().get(0);
                    convert.setLatestMessage(chatMessageMapper.convert(chatMessage));
                    Long unreadCount = chatMessageRepository.countUnreadFromUser(currentUser.getId(), user.getId());
                    convert.setUnreadMessagesCount(unreadCount);
                    return convert;
                }
            ).toList();

        log.info("Chatted users count: {}", chattedUsers.size());

        //now fetching groups
        Long currentUserId = currentUser.getId();

        List<GroupMember> memberships = groupMemberRepository.findByUserId(currentUserId);

        List<GroupResponse> allGroups = memberships.stream()
                .map(membership -> groupMapper.toGroupResponse(membership.getGroup()))
                .collect(Collectors.toList());


        return UserResponse.builder()
                .message("Users for chat fetched successfully")
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .userResponses(chattedUsers)
                .groupResponses(allGroups)
                .build();
    }
}
