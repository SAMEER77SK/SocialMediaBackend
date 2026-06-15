package com.example.social.media.serviceImpl;


import com.example.social.media.factories.groupJoinRequest.GroupJoinRequestFactory;
import com.example.social.media.request.GroupJoinRequestDto;
import com.example.social.media.response.GroupJoinRequestResponse;
import com.example.social.media.service.GroupJoinRequestService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class GroupJoinRequestServiceImpl implements GroupJoinRequestService {

    private final GroupJoinRequestFactory factory;


    @Transactional
    @Override
    public ResponseEntity<GroupJoinRequestResponse> processRequest(GroupJoinRequestDto dto) {

        GroupJoinRequestResponse perform = factory.getOperation(dto.getRequestType()).perform(dto);
        return ResponseEntity.ok(perform);

    }
}

