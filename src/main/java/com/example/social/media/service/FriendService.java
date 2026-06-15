package com.example.social.media.service;

import com.example.social.media.request.FriendRequest;
import com.example.social.media.response.FriendResponse;
import org.springframework.http.ResponseEntity;

public interface FriendService {

    ResponseEntity<FriendResponse> friendOperations(FriendRequest request);
}
