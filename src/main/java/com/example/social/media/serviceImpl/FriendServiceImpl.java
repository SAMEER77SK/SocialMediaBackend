package com.example.social.media.serviceImpl;

import com.example.social.media.factories.friend.FriendFactory;
import com.example.social.media.factories.friend.FriendOperation;
import com.example.social.media.repository.FriendRepository;
import com.example.social.media.request.FriendRequest;
import com.example.social.media.response.FriendResponse;
import com.example.social.media.service.FriendService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FriendServiceImpl implements FriendService {
    private final FriendFactory friendFactory;
    @Override
    public ResponseEntity<FriendResponse> friendOperations(FriendRequest request) {
        FriendOperation friendOperation = friendFactory.getFriendOperation(request.getRequestType());
        FriendResponse friendResponse = friendOperation.perform(request);
        return ResponseEntity.ok(friendResponse);
    }
}
