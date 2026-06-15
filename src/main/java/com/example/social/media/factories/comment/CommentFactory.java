package com.example.social.media.factories.comment;

import com.example.social.media.factories.user.UserOperation;
import com.example.social.media.util.RequestType;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
@Component
@Slf4j
@RequiredArgsConstructor
public class CommentFactory {
    private final List<CommentOperation> commentOperations;


    Map<RequestType, CommentOperation> operationsMap = new HashMap<>();

    @PostConstruct
    public void fillingOperationsMap(){
        for (CommentOperation operations:commentOperations){
            operationsMap.put(operations.getRequestType(),operations);
            log.info("Registered CommentOperation for request type: {}", operations.getRequestType());
        }
        log.info("CommentFactory operations map initialized with {} operations", operationsMap.size());
    }

    public CommentOperation getCommentOperation(RequestType requestType){
        log.info("Retrieving CommentOperation for request type: {}", requestType);
        return operationsMap.get(requestType);
    }
}
