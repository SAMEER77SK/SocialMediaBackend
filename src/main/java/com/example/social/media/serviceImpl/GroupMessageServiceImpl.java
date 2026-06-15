package com.example.social.media.serviceImpl;


import com.example.social.media.authentication.JwtUtil;
import com.example.social.media.mapper.GroupMessageMapper;
import com.example.social.media.model.Group;
import com.example.social.media.model.GroupMessage;
import com.example.social.media.model.User;
import com.example.social.media.repository.GroupMessageRepository;
import com.example.social.media.request.GroupMessageRequest;
import com.example.social.media.response.GroupAllMsgResponse;
import com.example.social.media.response.GroupMessageResponse;
import com.example.social.media.service.GroupMessageService;
import com.example.social.media.validations.Validations;
import com.example.social.media.webSocket.GroupMessageDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class GroupMessageServiceImpl implements GroupMessageService {

    private final GroupMessageRepository groupMessageRepository;
    private final GroupMessageMapper groupMessageMapper;
    private final Validations validations;
    private final SimpMessagingTemplate simpMessagingTemplate;
    private final JwtUtil jwtUtil;

    @Override
    public void sendGroupMessages(GroupMessageDto groupMessageDto) {

        //  User currentUser = jwtUtil.getCurrentUser();
        Group group = validations.getGroupById(groupMessageDto.getGroupId());
        User sender = validations.getUserFromDataBase(groupMessageDto.getSenderId());
        validations.isGroupMember(groupMessageDto.getGroupId(),groupMessageDto.getSenderId());
        GroupMessage groupMessage = groupMessageMapper.toGroupMessage(groupMessageDto,group,sender);
        simpMessagingTemplate.convertAndSend
                ("/topic/group/"+groupMessageDto.getGroupId(),groupMessageDto);
        GroupMessage saved = groupMessageRepository.save(groupMessage);
        log.info("GroupMessage saved broadCaste successfully.");


    }
    @Override
    public ResponseEntity<GroupAllMsgResponse> getGroupChat(GroupMessageRequest groupMessageRequest){

        List<GroupMessageResponse> list = groupMessageRepository.findByGroupIdOrderBySentAtAsc(groupMessageRequest.getGroupId())
                .stream().map(groupMessageMapper::toGroupMessageResponse).toList();
        return ResponseEntity.ok(GroupAllMsgResponse
                .builder().messages(list).build());
    }


}
