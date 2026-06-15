package com.example.social.media.factories.message;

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
public class MessageFactory {
    private final List<MessageOperation> messageOperations;

    Map<RequestType, MessageOperation> operationsMap = new HashMap<>();

    @PostConstruct
    public void fillingOperationsMap(){
        for (MessageOperation operation: messageOperations){
            operationsMap.put(operation.getRequestType(),operation);
            log.info("Registered MessageOperation for request type: {}", operation.getRequestType());
        }
        log.info("MessageFactory operations map initialized with {} operations", operationsMap.size());
    }
    public MessageOperation getMessageOpertion(RequestType requestType){
        log.info("Retrieving MessageOperation for request type: {}", requestType);
        return operationsMap.get(requestType);
    }
}
