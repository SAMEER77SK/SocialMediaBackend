package com.example.social.media.service;


import com.example.social.media.request.GroupJoinRequestDto;
import com.example.social.media.response.GroupJoinRequestResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;

public interface GroupJoinRequestService {


    @Transactional
    ResponseEntity <GroupJoinRequestResponse> processRequest(GroupJoinRequestDto dto);
}
