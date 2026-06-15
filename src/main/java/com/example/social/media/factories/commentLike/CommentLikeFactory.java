package com.example.social.media.factories.commentLike;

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
public class CommentLikeFactory {
    private final List<CommentLikeOperation> commentLikeOperations;
    Map<RequestType,CommentLikeOperation> operationsMap = new HashMap<>();

    @PostConstruct
    public void fillingOperationsMap(){
        for (CommentLikeOperation operation:commentLikeOperations){
            operationsMap.put(operation.getRequestType(),operation);
            log.info("Registered CommentLikeOperation for request type: {}", operation.getRequestType());
        }
        log.info("CommentLikeFactory operations map initialized with {} operations", operationsMap.size());
    }

    public CommentLikeOperation getCommentLikeOperation(RequestType requestType){
        log.info("Retrieving CommentLikeOperation for request type: {}", requestType);
        return operationsMap.get(requestType);
    }
}
