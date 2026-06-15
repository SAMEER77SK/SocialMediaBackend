package com.example.social.media.factories.post;

import com.example.social.media.mapper.PostMapper;
import com.example.social.media.model.Post;
import com.example.social.media.repository.PostRepository;
import com.example.social.media.request.PostRecommendationRequest;
import com.example.social.media.request.PostRequest;
import com.example.social.media.response.PostRecommendationResponse;
import com.example.social.media.response.PostResponse;
import com.example.social.media.util.RequestType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecommendPosts implements PostOperation{
    private final RestTemplate restTemplate;
    private final PostRepository postRepository;
    private final PostMapper postMapper;

    @Value("${ai.model.posts.recommendation.url}")
    private String aiModelUrl;

    @Override
    public RequestType getRequestType() {
        return RequestType.RECOMMEND_POSTS;
    }

    @Override
    public PostResponse perform(PostRequest request) {

        PostRecommendationRequest recommendationRequest = PostRecommendationRequest.builder()
                .topk(request.getTopk())
                .query(request.getQuery()).build();

    try{

        PostRecommendationResponse postRecommendationResponse = restTemplate.postForObject(aiModelUrl + "/recommend", recommendationRequest, PostRecommendationResponse.class);
        if (postRecommendationResponse.getResults()!= null && !postRecommendationResponse.getResults().isEmpty()) {
            List<Long> ids = postRecommendationResponse.getResults().stream().map(recommendation -> recommendation.getId()).toList();
            Map<Long, Post> postMap =
                    postRepository.findAllById(ids)
                            .stream()
                            .collect(Collectors.toMap(Post::getId, Function.identity()));

            List<PostResponse> postResponses =
                    ids.stream()
                            .map(postMap::get)
                            .filter(Objects::nonNull)
                            .map(postMapper::convert)
                            .toList();

            return PostResponse.builder()
                    .posts(postResponses)
                    .build();
        }
    } catch (RestClientException e) {
        log.info("Error while calling AI model for post recommendations: {}", e.getMessage());
    }
        return PostResponse.builder().posts(new ArrayList<>()).message("no posts fetched").build();
    }
    }
