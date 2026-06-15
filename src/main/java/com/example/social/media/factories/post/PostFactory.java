package com.example.social.media.factories.post;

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
public class PostFactory {
    private final List<PostOperation> postOperations;
    Map<RequestType, PostOperation> operationsMap = new HashMap<>();

    @PostConstruct
    public void fillingOperationsMap(){
        for (PostOperation operation : postOperations){
            operationsMap.put(operation.getRequestType(), operation);
            log.info("Registered PostOperation for request type: {}", operation.getRequestType());
        }
        log.info("PostFactory operations map initialized with {} operations", operationsMap.size());
    }

    public PostOperation getPostOperation(RequestType requestType){
        log.info("Retrieving PostOperation for request type: {}", requestType);
        return operationsMap.get(requestType);
    }
}

