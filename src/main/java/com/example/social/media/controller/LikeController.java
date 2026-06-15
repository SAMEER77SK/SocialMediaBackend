package com.example.social.media.controller;
import com.example.social.media.request.LikeRequest;
import com.example.social.media.request.PaginationRequest;
import com.example.social.media.response.LikeResponse;
import com.example.social.media.service.LikeService;
import com.example.social.media.util.RequestType;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/like")
@CrossOrigin(origins = "*")
public class LikeController {
    private final LikeService likeService;

    @PostMapping("/like-unlike")
    public ResponseEntity<LikeResponse> addLike(@RequestBody LikeRequest request) {
        request.setRequestType(RequestType.CREATE);
        return likeService.likeOperations(request);
    }

    @GetMapping("/get/{postId}")
    public ResponseEntity<LikeResponse> getLikesByPost(@PathVariable Long postId,
                                                       @RequestParam(defaultValue = "0") Integer pageNumber,
                                                       @RequestParam(defaultValue = "10") Integer pageSize,
                                                       @RequestParam(defaultValue = "likedAt") String sortBy,
                                                       @RequestParam(defaultValue = "desc") String sortDir
                                                       ) {
        PaginationRequest paginationRequest = PaginationRequest.builder().pageNumber(pageNumber).pageSize(pageSize).sortBy(sortBy).sortDir(sortDir).build();
        LikeRequest request = new LikeRequest();
        request.setPostId(postId);
        request.setRequestType(RequestType.FETCH_ALL);
        request.setPaginationRequest(paginationRequest);
        return likeService.likeOperations(request);
    }

}
