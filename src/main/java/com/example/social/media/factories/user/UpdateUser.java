package com.example.social.media.factories.user;

import com.example.social.media.fileManipulation.FileStorageService;
import com.example.social.media.mapper.UserMapper;
import com.example.social.media.model.User;
import com.example.social.media.redis.UserCacheService;
import com.example.social.media.repository.UserRepository;
import com.example.social.media.request.UserRequest;
import com.example.social.media.response.UserResponse;
import com.example.social.media.util.RequestType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;

@Service
@RequiredArgsConstructor
@Slf4j
public class UpdateUser implements UserOperation {
    private final UserRepository userRepository;
    private final PasswordEncoder encoder;
    private final FileStorageService fileStorageService;
    private final UserCacheService userCacheService;
    private final UserMapper userMapper;

//    private static final String UPLOAD_DIR = "C://Users//asus//Pictures//Saved Pictures/";

    @Override
    public RequestType getRequestType() {
        return RequestType.UPDATE;
    }

    @Override
    public UserResponse perform(UserRequest request) {
        User user = userRepository.findById(request.getId()).orElseThrow(() -> new RuntimeException("User not found"));
    log.info("Updating user with ID: {}", request.getId());
//    File uploadDir = new File(UPLOAD_DIR);
//    if (!uploadDir.exists()) {
//        uploadDir.mkdirs();
//        log.info("Created upload directory at {}", UPLOAD_DIR);
//    }


//    String filePath = UPLOAD_DIR + "user_" + System.currentTimeMillis() + "_" + request.getProfilePicUrl().getOriginalFilename();
//    request.getProfilePicUrl().transferTo(new File(filePath));
//    log.info("Profile picture uploaded to {}", filePath);
    if (request.getUserName() != null){
        user.setUserName(request.getUserName());
    }
    if (request.getFirstName() != null) {
        user.setFirstName(request.getFirstName());
    }
    if (request.getLastName() != null) {
        user.setLastName(request.getLastName());
    }
    if (request.getPhoneNumber() != null) {
        user.setPhoneNumber(request.getPhoneNumber());
    }
    if (request.getBio() != null) {
        user.setBio(request.getBio());
    }
    if (request.getDob() != null) {
        user.setDob(request.getDob());
    }
    if (request.getEmail() != null) {
        user.setEmail(request.getEmail());
    }
    if (request.getGender() != null) {
        user.setGender(request.getGender());
    }
    if (request.getLocation() != null) {
        user.setLocation(request.getLocation());
    }
//    if (request.getPasswordHash() != null) {
//        user.setPasswordHash(encoder.encode(request.getPasswordHash()));
//    }
    if (request.getUserName() != null) {
        user.setUserName(request.getUserName());
    }
    if (request.getPrivacySetting() != null) {
        user.setPrivacySetting(request.getPrivacySetting());
    }
    if (request.getProfilePicUrl() != null) {
        String filePath = fileStorageService.storeFile(request.getProfilePicUrl());
        user.setProfilePicUrl(filePath);
    }
    if (request.getCoverPicUrl() != null) {
        String filePath = fileStorageService.storeFile(request.getCoverPicUrl());
        user.setCoverPicUrl(filePath);
    }
    if (request.getCountry() != null) {
        user.setCountry(request.getCountry());
    }
        User save = userRepository.save(user);

        log.info("User with ID: {} updated successfully", request.getId());
        UserResponse convert = userMapper.convert(save);
        userCacheService.addUserToRedis(convert);
        return UserResponse.builder().
                message("User updated successfully")
                .build();
    }
}
