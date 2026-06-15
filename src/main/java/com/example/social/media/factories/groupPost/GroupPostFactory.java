package com.example.social.media.factories.groupPost;

import com.example.social.media.util.RequestType;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class GroupPostFactory {

    private final List<GroupPostOperation> operations;
    private final Map<RequestType, GroupPostOperation> operationMap = new HashMap<>();

    @PostConstruct
    public void init() {
        for (GroupPostOperation operation : operations) {
            operationMap.put(operation.getRequestType(), operation);
            log.info("Registered GroupPostOperation for request type: {}", operation.getRequestType());
        }
        log.info("GroupPostFactory operations map initialized with {} operations", operationMap.size());

    }

    public GroupPostOperation getOperation(RequestType requestType) {
        GroupPostOperation operation = operationMap.get(requestType);
        log.info("Retrieving GroupPostOperation for request type: {}", requestType);

        return operation;
    }
}
