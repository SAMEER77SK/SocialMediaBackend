package com.example.social.media.mapper;

import com.example.social.media.authentication.JwtUtil;
import com.example.social.media.model.Friend;
import com.example.social.media.model.User;
import com.example.social.media.repository.FriendRepository;
import com.example.social.media.response.UserResponse;
import com.example.social.media.util.Status;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UserMapper {
    private final FriendRepository friendRepository;

    public UserResponse convert(User user) {

        UserResponse build = UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .userName(user.getUserName())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .phoneNumber(user.getPhoneNumber())
                .bio(user.getBio())
                .location(user.getLocation())
                .dob(user.getDob())
                .gender(user.getGender())
                .privacySetting(user.getPrivacySetting())
                .signupDate(user.getSignupDate())
                .country(user.getCountry())
                .isVerified(user.getIsVerified())
//                .profilePicUrl(Optional.ofNullable(user.getProfilePicUrl()).orElse(""))
//                .coverPicUrl(Optional.ofNullable(user.getCoverPicUrl()).orElse(""))
//                .status(getFriendStatus(JwtUtil.getCurrentUser(),user))
                .build();

        //setting profile pic url
        if (user.getProfilePicUrl()!=null){
          if (user.getProfilePicUrl().startsWith("/uploads/")){
              build.setProfilePicUrl(user.getProfilePicUrl().substring("/uploads/".length()));
          }else {
    build.setProfilePicUrl(user.getProfilePicUrl());
}
      }else {
            build.setProfilePicUrl("");
        }

        //setting cover pic url
        if (user.getCoverPicUrl()!=null){
          if (user.getCoverPicUrl().startsWith("/uploads/")){
              build.setCoverPicUrl(user.getCoverPicUrl().substring("/uploads/".length()));
          }else {
    build.setCoverPicUrl(user.getCoverPicUrl());
}
      }else {
            build.setCoverPicUrl("");
        }

        //setting friend count
        long count = friendRepository.countFriendsByUserId(user.getId());
        build.setFriends(count);
        return build;
    }

}
