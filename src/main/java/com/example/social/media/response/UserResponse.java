package com.example.social.media.response;

import com.example.social.media.util.Country;
import com.example.social.media.util.Gender;
import com.example.social.media.util.PrivacySetting;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserResponse {
  //for pagination
    private Integer pageNumber;
    private Integer pageSize;
    private Long totalElements;
    private Integer totalPages;

    private String message; //this field is to give message while creating,updating,and deleting
    private Long id;                // primary key
    private String email;              // unique, not null     // not null
    private String userName;
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private String bio;
    private String profilePicUrl;
    private String coverPicUrl;
    private String location;
    private LocalDate dob;                  // date of birth
    private Gender gender;
    private PrivacySetting privacySetting;
    private LocalDateTime signupDate;
    private Country country;
    private Boolean isVerified;

    private List<UserResponse> userResponses; // this field is to fetch all users

    private Map<String,String> tokens; // this field is to return token while login and signup

    private Long friends;

    private String status; //this field is to show if the user is friend or has sent friend request to the current user

    private Long friendId; // this field is to store the id of the friend request

    private ChatMessageResponse LatestMessage; // this field is to show latest message in chat user list

    private Long unreadMessagesCount; // this field is to show count of unread messages

    private List<GroupResponse> groupResponses; // this field is to fetch chats /

}
