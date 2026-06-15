package com.example.social.media.factories.friend;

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
public class FriendFactory {
    private final List<FriendOperation> friendOperations;
    Map<RequestType, FriendOperation> operationsMap = new HashMap<>();

    @PostConstruct
    public void fillingOperationsMap(){
        for (FriendOperation operations : friendOperations){
            operationsMap.put(operations.getRequestType(),operations);
            log.info("Registered FriendOperation for request type: {}", operations.getRequestType());
        }
        log.info("FriendFactory operations map initialized with {} operations", operationsMap.size());
    }

    public FriendOperation getFriendOperation(RequestType requestType){
        log.info("Retrieving FriendOperation for request type: {}", requestType);
        return operationsMap.get(requestType);
    }
}
