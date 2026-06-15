package com.example.social.media.factories.groupMember;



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
public class GroupMemberFactory {
    private final List<GroupMemberOperation> groupMemberOperations;
    Map<RequestType, GroupMemberOperation> operationMap = new HashMap<>();

    @PostConstruct
    public void fillOperationMap() {
        for(GroupMemberOperation groupMemberOperation : groupMemberOperations) {
            operationMap.put(groupMemberOperation.getRequestType(), groupMemberOperation);
            log.info("Fill operation map for group member operation {}", groupMemberOperation.getRequestType());
        }
        log.info("Fill operation map for group member operation {}", operationMap.size());
    }
    public GroupMemberOperation getGroupMemberOperation(RequestType requestType) {
        return operationMap.get(requestType);
    }
}
