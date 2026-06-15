package com.example.social.media.factories.group;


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
public class GroupFactory {
    private final List<GroupOperation> groupOperations;
    Map<RequestType, GroupOperation> operationMap= new HashMap<>();
    @PostConstruct
    public void fillingOperationsMap(){
        for(GroupOperation operation : groupOperations){
            operationMap.put(operation.getRequestType(), operation);
            log.info("group operation has been initialized for request type {}",operation.getRequestType());
        }
        log.info("group operations have been initialized with {} operations",groupOperations.size());
    }
    public GroupOperation getGroupOperation(RequestType requestType){
        return operationMap.get(requestType);
    }
}
