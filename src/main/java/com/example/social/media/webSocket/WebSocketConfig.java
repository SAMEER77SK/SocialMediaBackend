package com.example.social.media.webSocket;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker//enables websocket message handling, backed by a message broker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
    registry.addEndpoint("/ws")         //endpoint for the websocket connection
            .setAllowedOriginPatterns("*") //allow all origins
            .addInterceptors(new WebSocketHandshakeLogger()); //add handshake logger
//            .withSockJS(); //use SockJS fallback options
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        //prefix for messages from server to client
        registry.enableSimpleBroker("/topic/","/queue/");
        //prefix for messages from client to server(controller)
        registry.setApplicationDestinationPrefixes("/app");
    }
}
