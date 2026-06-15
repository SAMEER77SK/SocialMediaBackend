package com.example.social.media.service;

import com.example.social.media.request.GroupPostRequest;
import com.example.social.media.response.GroupPostResponse;
import org.springframework.http.ResponseEntity;

public interface GroupPostService {
    ResponseEntity<GroupPostResponse> groupPostOperation(GroupPostRequest groupPostRequest);
}
