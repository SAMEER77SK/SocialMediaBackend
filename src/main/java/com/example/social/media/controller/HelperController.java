package com.example.social.media.controller;

import com.example.social.media.response.CountryResponse;
import com.example.social.media.response.PostResponse;
import com.example.social.media.service.PostService;
import com.example.social.media.util.Country;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

@RestController
@RequiredArgsConstructor
@Slf4j
@RequestMapping("/public")
public class HelperController {
    private final PostService postService;

    @GetMapping("/countries")
    public List<CountryResponse> getCountries(){
        return Arrays.stream(Country.values())
                .map(c->new CountryResponse(
                        c.name(),
                        c.getLabel(),
                        c.getDialCode()
                ))
                .sorted(Comparator.comparing(CountryResponse::label))
                .toList();
    }

    @GetMapping("/get")
    public List<PostResponse> getAll(){
        return postService.getAll();
    }
}
