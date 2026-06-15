package com.example.social.media.serviceImpl;

import com.example.social.media.factories.groupPost.GroupPostFactory;
import com.example.social.media.factories.groupPost.GroupPostOperation;
import com.example.social.media.request.GroupPostRequest;
import com.example.social.media.response.GroupPostResponse;
import com.example.social.media.service.GroupPostService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GroupPostServiceImpl implements GroupPostService {

    private final GroupPostFactory groupPostFactory;

    @Override
    public ResponseEntity<GroupPostResponse> groupPostOperation(GroupPostRequest groupPostRequest) {

        GroupPostOperation operation =
                groupPostFactory.getOperation(groupPostRequest.getRequestType());

        GroupPostResponse response = operation.perform(groupPostRequest);

        return ResponseEntity.ok(response);
    }
}
