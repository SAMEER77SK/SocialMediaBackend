package com.example.social.media.serviceImpl;
import com.google.firebase.messaging.Notification;
import com.example.social.media.model.UserFcmToken;
import com.example.social.media.repository.UserFcmTokenRepository;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.Message;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class FireBaseNotificationService {

    private final UserFcmTokenRepository userFcmTokenRepository;

    public FireBaseNotificationService(UserFcmTokenRepository userFcmTokenRepository) {
        this.userFcmTokenRepository = userFcmTokenRepository;
    }

    public void sendToUser(Long userId, String title, String body,String type, String referenceId) {
        List<UserFcmToken> tokens = userFcmTokenRepository.findByUserId(userId);

        if (tokens.isEmpty()) {
            System.out.println("No FCM tokens found for userId = " + userId);
            return;
        }

        for (UserFcmToken t : tokens) {
            send(t.getToken(), title, body,type,referenceId);
        }
    }

    public String send(String token, String title, String body,String type , String referenceId) {
        System.out.println("FCM TOKEN RECEIVED = " + token);

        try {
            Message message = Message.builder()
                    .setToken(token)
                    .setNotification(Notification.builder()
                            .setTitle(title)
                            .setBody(body)
                            .build())
                    .putData("type",type)
                    .putData("referenceId",referenceId)
                    .build();


            String response = FirebaseMessaging.getInstance().send(message);
            System.out.println("Firebase response = " + response);
            return response;


        } catch (Exception e) {
            e.printStackTrace();
            return e.getMessage();
        }
    }

    public String sendToToken(String token, String title, String body) {
        try {
            log.info("🔔 Sending FCM to token={}", mask(token));

            Message message = Message.builder()
                    .setToken(token)
                    .setNotification(Notification.builder()
                            .setTitle(title)
                            .setBody(body)
                            .build())
                    .build();

            String response = FirebaseMessaging.getInstance().send(message);
            log.info("✅ FCM sent. Response={}", response);
            return response;

        } catch (Exception e) {
            log.error("❌ FCM send failed", e);
            return e.getMessage();
        }
    }

    private String mask(String token) {
        if (token == null || token.length() < 10) return token;
        return token.substring(0, 6) + "..." + token.substring(token.length() - 4);
    }
}
