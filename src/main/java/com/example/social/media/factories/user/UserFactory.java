package com.example.social.media.factories.user;

import com.example.social.media.repository.ChatMessageRepository;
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
public class UserFactory {
    private final List<UserOperation> userOperations;

    Map<RequestType, UserOperation> operationsMap = new HashMap<>();

    @PostConstruct
    public void fillingOperationsMap(){
        for (UserOperation operations:userOperations){
            operationsMap.put(operations.getRequestType(),operations);
            log.info("Registered UserOperation for request type: {}", operations.getRequestType());
        }
        log.info("UserFactory operations map initialized with {} operations", operationsMap.size());

    }

    public UserOperation getUserOperation(RequestType requestType){
        log.info("Retrieving UserOperation for request type: {}", requestType);
        return operationsMap.get(requestType);
    }
}
