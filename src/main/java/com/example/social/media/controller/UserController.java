package com.example.social.media.controller;
import com.example.social.media.authentication.JwtUtil;
import com.example.social.media.ip.IpUtils;
import com.example.social.media.request.LoginRequest;
import com.example.social.media.request.PaginationRequest;
import com.example.social.media.request.UserRequest;
import com.example.social.media.response.UserResponse;
import com.example.social.media.service.UserService;
import com.example.social.media.util.RequestType;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@RequestMapping("/user")
public class UserController {
    private final UserService userService;

    @PostMapping(value = "/signup", consumes = {"multipart/form-data"})
    public ResponseEntity<UserResponse> signUp(@ModelAttribute UserRequest request){
        return userService.signUp(request);
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody LoginRequest request, HttpServletRequest httpServletRequest){
        String ip  = IpUtils.extractClientIP(httpServletRequest);
        return userService.login(request, ip);
    }


    @PostMapping("/refresh")
    public ResponseEntity<Map<String, String>> refresh(@RequestBody Map<String, String> request) {
        return userService.refresh(request);
    }

    @PutMapping(value = "/update", consumes = {"multipart/form-data"})
    public ResponseEntity<UserResponse> userOperations(@ModelAttribute UserRequest request){
        request.setId(JwtUtil.getCurrentUserId());
        request.setRequestType(RequestType.UPDATE);
        return userService.userOperations(request);
    }

    @GetMapping("/get/{id}")
    public ResponseEntity<UserResponse> getById(@PathVariable Long id){
        UserRequest request = UserRequest.builder().id(id).requestType(RequestType.FETCH).build();
        return userService.userOperations(request);
    }

    @GetMapping("/get")
    public ResponseEntity<UserResponse> getAll(
            @RequestParam(defaultValue = "0") int pageNumber,
            @RequestParam(defaultValue = "5") int pageSize,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(defaultValue = "") String searchQuery
    ){
        PaginationRequest paginationRequest = PaginationRequest.builder().pageNumber(pageNumber)
                .pageNumber(pageNumber)
                .pageSize(pageSize)
                .sortBy(sortBy)
                .sortDir(sortDir).build();

        UserRequest request = UserRequest.builder()
                .requestType(RequestType.FETCH_ALL)
                .paginationRequest(paginationRequest)
                .searchQuery(searchQuery)
                .build();
        return userService.userOperations(request);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<UserResponse> deleteById(@PathVariable Long id) {
        UserRequest request = UserRequest.builder().id(id).requestType(RequestType.DELETE).build();
        return userService.userOperations(request);
    }

    @GetMapping("/getCurrentUser")
    public ResponseEntity<UserResponse> getLoggedInUser(){
        return userService.getLoggedInUser();
    }

    @GetMapping("/getAll")
    public ResponseEntity<UserResponse> getAllUsersForRecommendation(){
        UserRequest request = UserRequest.builder().requestType(RequestType.FETCH_ALL_FRIEND_REQUESTS).build();
        return userService.userOperations(request);
    }

    @PostMapping("/generateOtp")
    public ResponseEntity<UserResponse> generateOtp(@RequestBody UserRequest request) {
        request.setRequestType(RequestType.GENERATE_OTP);
        return userService.userOperations(request);
    }

    @PostMapping("/validateOtp")
    public ResponseEntity<UserResponse> validateOtp(@RequestBody UserRequest request) {
        request.setRequestType(RequestType.VALIDATE_OTP);
        return userService.userOperations(request);
    }

    @PutMapping("/forgotPassword")
    public ResponseEntity<UserResponse> forgotPassword(@RequestBody UserRequest request) {
        request.setRequestType(RequestType.FORGOT_PASSWORD);
        return userService.userOperations(request);
    }

    @PutMapping("/changePassword")
    public ResponseEntity<UserResponse> changePassword(@RequestBody UserRequest request) {
        request.setRequestType(RequestType.CHANGE_PASSWORD);
        return userService.userOperations(request);
    }

    @GetMapping("/recommendations")
    public ResponseEntity<UserResponse> getUserRecommendations(@RequestParam(defaultValue = "0") int pageNumber,
                                                               @RequestParam(defaultValue = "6") int pageSize) {
        PaginationRequest paginationRequest = PaginationRequest.builder()
                .pageNumber(pageNumber)
                .pageSize(pageSize).build();
        UserRequest request = UserRequest.builder().requestType(RequestType.RECOMMEND_USERS).top_k(10L).paginationRequest(paginationRequest).build();
        return userService.userOperations(request);
    }

    @GetMapping("/usersForChat")
    public ResponseEntity<UserResponse> getUsersForChat
            (@RequestParam(defaultValue = "0") Long pageNumber,
             @RequestParam(defaultValue = "5") Long pageSize){
        PaginationRequest paginationRequest = PaginationRequest.builder()
                .pageNumber(Math.toIntExact(pageNumber))
                .pageSize(Math.toIntExact(pageSize)).build();
        UserRequest request = UserRequest.builder()
                .requestType(RequestType.USERS_FOR_CHAT)
                .paginationRequest(paginationRequest)
                .build();
        return userService.userOperations(request);
    }

}
