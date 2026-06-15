package com.example.social.media.factories.user;

import com.example.social.media.mapper.UserMapper;
import com.example.social.media.model.User;
import com.example.social.media.repository.UserRepository;
import com.example.social.media.request.UserRequest;
import com.example.social.media.response.UserResponse;
import com.example.social.media.util.RequestType;
import com.example.social.media.validations.Validations;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class FetchAllUser implements UserOperation {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final Validations validations;
    @Override
    public RequestType getRequestType() {
        return RequestType.FETCH_ALL;
    }

    @Override
    public UserResponse perform(UserRequest request) {

        Pageable pageable = validations.createPageable(request.getPaginationRequest());

        log.info("Fetching all users");
        Page<User> page;

        if (request.getSearchQuery()!=null || !request.getSearchQuery().equals("")){
            log.info("Search query provided: {}", request.getSearchQuery());
             page = userRepository.findByUserNameStartingWithIgnoreCase(request.getSearchQuery(), pageable);
        }else {
             page = userRepository.findAll(pageable);
        }
        List<User> users = page.getContent();
        log.info("Fetched {} users", users.size());
        log.info("no of pages: {}", page.getTotalPages());
        log.info("total elements: {}", page.getTotalElements());


        return UserResponse.builder()
                .message("All Users fetched successfully")
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .userResponses(users.stream().map(userMapper::convert).toList())
                .build();
    }
}
