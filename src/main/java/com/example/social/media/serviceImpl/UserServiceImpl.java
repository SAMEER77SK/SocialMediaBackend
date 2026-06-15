package com.example.social.media.serviceImpl;

import com.example.social.media.authentication.JwtUtil;
import com.example.social.media.exceptionalHandling.WrongIdentifierException;
import com.example.social.media.exceptionalHandling.WrongPasswordException;
import com.example.social.media.factories.user.UserFactory;
import com.example.social.media.factories.user.UserOperation;
import com.example.social.media.mapper.UserMapper;
import com.example.social.media.model.Location;
import com.example.social.media.model.User;
import com.example.social.media.redis.UserCacheService;
import com.example.social.media.repository.LocationRepository;
import com.example.social.media.repository.UserRepository;
import com.example.social.media.request.LoginRequest;
import com.example.social.media.request.UserRequest;
import com.example.social.media.response.UserResponse;
import com.example.social.media.fileManipulation.FileStorageService;
import com.example.social.media.service.UserService;
import com.example.social.media.util.PrivacySetting;
import io.jsonwebtoken.ExpiredJwtException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {
    private final UserFactory factory;
    private final UserRepository userRepository;
    private final PasswordEncoder encoder;
    private final FileStorageService fileStorageService;
    private final AuthenticationManager manager;
    private final JwtUtil jwtUtil;
    private final UserMapper userMapper;
    private final LocationRepository locationRepository;
    private final RestTemplate restTemplate;
    private final UserCacheService userCacheService;


    //    private static final String UPLOAD_DIR = "C://Users//asus//Pictures//Saved Pictures/";
    @Override
    public ResponseEntity<UserResponse> userOperations(UserRequest request) {
        UserOperation createOperation = factory.getUserOperation(request.getRequestType());
        UserResponse userResponse = createOperation.perform(request);
        return new ResponseEntity<>(userResponse, HttpStatus.OK);

//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        Object principal = authentication.getPrincipal();
//        if (principal instanceof CustomUserDetails userDetails) {
//            String username = userDetails.getUsername();
//            Long id = userDetails.getId();
//            log.info("Authenticated user: {}", username);
//            System.out.println(id + username);
//        } else {
//            log.info("Principal is not an instance of UserDetails");
//        }
    }

    @Override
    public ResponseEntity<UserResponse> signUp(UserRequest request) {

        /// Check if user with email or username or phone number already exists

        userRepository.findByUserName(request.getUserName()).ifPresent(user -> {
            log.error("Attempt to register with existing username: {}", request.getUserName());
            throw new WrongIdentifierException("User already exists with username: " + request.getUserName());
        });

        userRepository.findByEmail(request.getEmail()).ifPresent(user -> {
            log.error("Attempt to register with existing email: {}", request.getEmail());
            throw new WrongIdentifierException("User already exists with email: " + request.getEmail());
        });

        userRepository.findByPhoneNumber(request.getPhoneNumber()).ifPresent(user -> {
            log.error("Attempt to register with existing phone number: {}", request.getPhoneNumber());
            throw new WrongIdentifierException("User already exists with phone number: " + request.getPhoneNumber());
        });

        try {
            User user = User.builder()
                    .bio(request.getBio())
                    .dob(request.getDob())
                    .firstName(request.getFirstName())
                    .lastName(request.getLastName())
                    .phoneNumber(request.getPhoneNumber())
                    .email(request.getEmail())
                    .gender(request.getGender())
                    .location(request.getLocation())
                    .passwordHash(encoder.encode(request.getPasswordHash()))
                    .userName(request.getUserName())
                    .privacySetting(request.getPrivacySetting())
//                    .profilePicUrl("/uploads/" + profilePicFile)
//                    .coverPicUrl("/uploads/" + coverPicFile)
                    .userName(request.getUserName())
                    .country(request.getCountry())
                    .isVerified(false) // default false, can be updated later
                    .build();
if (request.getProfilePicUrl()!=null){
    String profilePicFile = fileStorageService.storeFile(request.getProfilePicUrl());
    user.setProfilePicUrl("/uploads/" + profilePicFile);
}if (request.getCoverPicUrl()!=null){
                String coverPicFile = fileStorageService.storeFile(request.getCoverPicUrl());
    user.setCoverPicUrl("/uploads/" + coverPicFile);
}if (request.getPrivacySetting()==null){
    user.setPrivacySetting(PrivacySetting.PUBLIC);
            }
            userRepository.save(user);
            log.info("User created successfully: {}", user.getEmail());


        } catch (Exception e) {
            log.error("Error creating user: {}", e.getMessage());
            throw new RuntimeException("Failed to create user : "+ e.getMessage());
        }

        ResponseEntity<Map<String, String>> login = login(LoginRequest.builder()
                .identifier(request.getEmail())
                .password(request.getPasswordHash())
                .build(), null);

        return new ResponseEntity<>(UserResponse.builder()
                .message("User Created Successfully")
                .tokens(login.getBody())
                .email(request.getEmail())
                .build(), HttpStatus.OK);


    }

    @Override

    public ResponseEntity<Map<String, String>> login(LoginRequest request, String  ip) {
        log.info("Login attempt for identifier: {}", request.getIdentifier());

        // 1. Check if user exists
        User user = userRepository.findByEmail(request.getIdentifier())
                .or(() -> userRepository.findByUserName(request.getIdentifier()))
                .or(() -> userRepository.findByPhoneNumber(request.getIdentifier()))
                .orElse(null);

        if (user == null) {
            log.error("User not found for identifier: {}", request.getIdentifier());
            throw new WrongIdentifierException("User not found with given identifier");
        }

        try {
            // 2. Authenticate
            manager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getIdentifier(), request.getPassword())
            );
            log.info("Authentication successful for user: {}", user.getEmail());

            // 3. Generate JWT with id + identifier
            String accessToken = jwtUtil.generateAccessToken(request.getIdentifier(), user);
            String refreshToken = jwtUtil.generateRefreshToken(request.getIdentifier(), user);
            log.info("JWT tokens generated for user: {}", user.getEmail());

            // 4. Return response
            Map<String, String> jwtToken = Map.of(
                    "refreshToken", refreshToken,
                    "accessToken", accessToken
            );

            String url = "http://ip-api.com/json/" + ip +
                    "?fields=status,message,country,regionName,city,lat,lon,query";

            Map<String, Object> response = restTemplate.getForObject(url, Map.class);

            Location geo = new Location();

            Optional<Location> location = locationRepository.findByUser_Id(user.getId());
            if (location.isEmpty()) {

                if (response == null || !"success".equals(response.get("status"))) {
                    geo.setCity("Unknown");
                    geo.setCountry("Unknown");
                    geo.setState("Unknown");
                    geo.setIp(ip);
                    geo.setUser(user);
                    locationRepository.save(geo);


                } else {
                    geo.setIp((String) response.get("query"));
                    geo.setCountry((String) response.get("country"));
                    geo.setState((String) response.get("regionName"));
                    geo.setCity((String) response.get("city"));
                    geo.setLatitude((Double) response.get("lat"));
                    geo.setLongitude((Double) response.get("lon"));
                    geo.setUser(user);
                    locationRepository.save(geo);

                }
            }
            else {
                geo = location.get();
                geo.setIp((String) response.get("query"));
                geo.setCountry((String) response.get("country"));
                geo.setState((String) response.get("regionName"));
                geo.setCity((String) response.get("city"));
                geo.setLatitude((Double) response.get("lat"));
                geo.setLongitude((Double) response.get("lon"));
                geo.setUser(user);
                locationRepository.save(geo);
            }


            return ResponseEntity.ok(jwtToken);

        } catch (AuthenticationException e) {
            log.error("Authentication failed for user: {}. Reason: Wrong password.", request.getIdentifier());
            throw new WrongPasswordException("Invalid password");
        }
        catch (Exception e){
            log.error("Unexpected error during login for identifier {}: {}", request.getIdentifier(), e.getMessage());
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public ResponseEntity<Map<String, String>> refresh(Map<String, String> request) {
        String refreshToken = request.get("refreshToken");

        try {
            // 1. Validate refresh token
            String identifier = jwtUtil.extractSubject(refreshToken);
            Long userId = jwtUtil.extractUserId(refreshToken); // 👈 from claims

            // 2. Load user from DB
            User currentUser = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // 3. Generate new access and refresh token
            String newAccessToken = jwtUtil.generateAccessToken(identifier, currentUser);
            String newRefreshToken = jwtUtil.generateRefreshToken(identifier, currentUser);
            // 4. Return both tokens (reuse refresh token)
            Map<String, String> tokens = new HashMap<>();
            tokens.put("accessToken", newAccessToken);
            tokens.put("refreshToken", newRefreshToken);

        log.info("Access token refreshed for user: {}", currentUser.getEmail());

            return ResponseEntity.ok(tokens);

        } catch (ExpiredJwtException e) {
        throw new ExpiredJwtException(e.getHeader(),e.getClaims(),"refresh token expired");
        }
    }

    @Override
    public ResponseEntity<UserResponse> getLoggedInUser() {
//        userCacheService

        UserResponse currentUser = userMapper.convert(JwtUtil.getCurrentUser());
        log.info("Fetched current logged-in user: {}", currentUser.getEmail());
        return ResponseEntity.ok(currentUser);
    }
}