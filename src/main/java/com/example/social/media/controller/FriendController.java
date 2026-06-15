package com.example.social.media.controller;

import com.example.social.media.request.FriendRequest;
import com.example.social.media.response.FriendResponse;
import com.example.social.media.service.FriendService;
import com.example.social.media.util.RequestType;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/friend")
@CrossOrigin(origins = "*")
public class FriendController {
    private final FriendService friendService;

    @PostMapping("/create")
    public ResponseEntity<FriendResponse> sendFriendRequest(@RequestBody FriendRequest request){
        request.setRequestType(RequestType.CREATE);
        return friendService.friendOperations(request);
    }
    //    @GetMapping("/getById/{id}")
//    public ResponseEntity<FriendResponse> getById(@PathVariable Long id) {
//        FriendRequest request = FriendRequest.builder().id(id).requestType(RequestType.FETCH).build();
//        return friendService.friendOperations(request);
//    }
    @GetMapping("/getAllFriendRequests")
    public ResponseEntity<FriendResponse> getAllFriendRequests() {
        FriendRequest request = FriendRequest.builder().requestType(RequestType.FETCH_ALL_FRIEND_REQUESTS).build();
        return friendService.friendOperations(request);
    }
    @GetMapping("/getAllFriends")
    public ResponseEntity<FriendResponse> getAllFriends() {
        FriendRequest request = FriendRequest.builder().requestType(RequestType.FETCH_ALL_FRIENDS).build();
        return friendService.friendOperations(request);
    }
    //    @PutMapping("/update/{id}")
//    public ResponseEntity<FriendResponse> updateFriendRequest(@RequestBody FriendRequest request, @PathVariable Long id) {
//        request.setId(id);
//        request.setRequestType(RequestType.UPDATE);
//        return friendService.friendOperations(request);
//    }
    @PutMapping("/acceptFriendRequest")
    public ResponseEntity<FriendResponse> acceptFriendRequest(@RequestBody FriendRequest request) {
        request.setRequestType(RequestType.ACCEPT);
        return friendService.friendOperations(request);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<FriendResponse> deleteFriendRequest(@PathVariable Long id) {
        FriendRequest request = FriendRequest.builder().friendId(id).requestType(RequestType.DELETE).build();
        return friendService.friendOperations(request);
    }
    @GetMapping("/{id}")
    public ResponseEntity<FriendResponse> getFriendById(@PathVariable Long id) {
        FriendRequest request = FriendRequest.builder().friendId(id).requestType(RequestType.FETCH).build();
        return friendService.friendOperations(request);
    }

}
