package com.example.social.media.request;

import com.example.social.media.util.Country;
import com.example.social.media.util.Gender;
import com.example.social.media.util.PrivacySetting;
import com.example.social.media.util.RequestType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserRequest {
    private RequestType requestType; //this will be used for factory

    private Long id; //this will be used for update,delete and fetch in factory

    private String email;              // unique, not null
    private String passwordHash;       // not null
    private String userName;
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private String bio;
    private MultipartFile profilePicUrl;
    private MultipartFile coverPicUrl;
    private String location;
    private LocalDate dob;                  // date of birth
    private Gender gender;
    private PrivacySetting privacySetting;
    private Country country;

    private String otp; //for otp validation

    private String oldPassword; //for change password
    private String newPassword; //for change password
    //for pagination and sorting
//    private int PageNumber;
//    private int pageSize;
//    private String sortBy;
//    private String sortDir;
    private PaginationRequest paginationRequest;
    private String searchQuery;


    //for recommendation
    private Long top_k;
}
