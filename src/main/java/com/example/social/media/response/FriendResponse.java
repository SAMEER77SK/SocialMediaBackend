package com.example.social.media.response;

import com.example.social.media.util.Status;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FriendResponse {
    private Long id;
    private Status status;
    private Long user1Id; // The user who sent the friend request
    private Long user2Id; // The user who received the friend request
    private String userName; // username of the request sender
    private String bio;// Bio of the request sender
    private LocalDateTime createdAt;
    private String message;// this field is to give message while creating,updating,and deleting
    private String firstName; // this field is to fetch first name of the user
    private String lastName; // this field is to fetch last name of the user
    private String profilePicUrl; // this field is to fetch profile picture of the user

    private List<FriendResponse> friendResponses; // this field is to fetch all friends
}
