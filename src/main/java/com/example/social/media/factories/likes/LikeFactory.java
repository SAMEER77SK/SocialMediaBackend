package com.example.social.media.factories.likes;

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
public class LikeFactory {
    private final List<LikeOperation> likeOperations;
    private final Map<RequestType, LikeOperation> operationsMap = new HashMap<>();

    @PostConstruct
    public void fillingOperationsMap() {
        for (LikeOperation operation : likeOperations) {
            operationsMap.put(operation.getRequestType(), operation);
            log.info("Registered LikeOperation for request type: {}", operation.getRequestType());
        }
        log.info("LikeFactory operations map initialized with {} operations", operationsMap.size());
    }

    public LikeOperation getLikeOperation(RequestType requestType) {
        log.info("Retrieving LikeOperation for request type: {}", requestType);
        return operationsMap.get(requestType);
    }
}
