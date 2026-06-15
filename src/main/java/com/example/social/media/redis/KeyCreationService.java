package com.example.social.media.redis;

import com.example.social.media.authentication.JwtUtil;
import org.springframework.stereotype.Component;

@Component
public class KeyCreationService {

    public static String createUserKey(Long userId) {
        return "user::" + userId;
    }

//    public String createUsersForChatKey() {
//
//    }

    public static String createPostKey(Long postId) {
        return "post::" + postId;
    }

    public static String createPostsByUserKey(Long userId,int pageNumber, int pageSize) {
        return "postsByUser::"+ JwtUtil.getCurrentUserId() + "::" + userId + "::page::"+ pageNumber + "::size::"+ pageSize;
    }

    public static String createLikesByPostKey(Long postId, int pageNumber, int pageSize) {
        return "likesByPost::" + postId + "::page::"+ pageNumber + "::size::"+ pageSize;
    }

    public static String createCommentsByPostKey(Long postId,int pageNumber,int pageSize){
        return "commentsByPost::" + postId + "::page::"+ pageNumber + "::size::"+ pageSize;
    }

    public static String createRepliesByCommentKey(Long commentId,int pageNumber,int pageSize){
        return "repliesByComment::" + commentId + "::page::"+ pageNumber + "::size::"+ pageSize;
    }

    public static String createCommentLikesByCommentKey(Long commentLikeId, int pageNumber, int pageSize) {
        return "commentLikesByPost::" + commentLikeId + "::page::"+ pageNumber + "::size::"+ pageSize;
    }

    public static String getChatId(Long userA, Long userB) {
        long min = Math.min(userA, userB);
        long max = Math.max(userA, userB);
        return min + "_" + max;
    }

    public static String createChatKey(
            Long userId1,
            Long userId2,
            int pageNumber,
            int pageSize
    ) {
        String chatId = getChatId(userId1, userId2);

        return "chat::users::" + chatId
                + "::page::" + pageNumber
                + "::size::" + pageSize;
    }


}
