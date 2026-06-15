package com.example.social.media.factories.groupJoinRequest;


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
public class GroupJoinRequestFactory {

    private final List<GroupJoinRequestOperation> operations;
    private final Map<RequestType, GroupJoinRequestOperation> operationMap = new HashMap<>();

    @PostConstruct
    public void fillingOperations() {
        for (GroupJoinRequestOperation op : operations) {
            operationMap.put(op.getRequestType(), op);
            log.info("Registered Join Operation: {}", op.getRequestType());
        }
    }

    public GroupJoinRequestOperation getOperation(RequestType requestType) {
        GroupJoinRequestOperation operation = operationMap.get(requestType);

        if (operation == null) {
            log.error("RequestType {} not found in Factory", requestType);
            throw new RuntimeException("This action is not supported yet!");
        }

        return operation;
    }
}
