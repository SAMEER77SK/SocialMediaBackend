package com.example.social.media.webSocket;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;

public class WebSocketHandshakeLogger implements HandshakeInterceptor {

    private static final Logger log = LoggerFactory.getLogger(WebSocketHandshakeLogger.class);

    @Override
    public boolean beforeHandshake(
            ServerHttpRequest request,
            ServerHttpResponse response,
            WebSocketHandler wsHandler,
            Map<String, Object> attributes) throws Exception {

        log.info("🔗 WebSocket handshake initiated");
        log.info("Client address: {}", request.getRemoteAddress());
        log.debug("Headers: {}", request.getHeaders());
        log.debug("Request URI: {}", request.getURI());

        // Optionally store client IP in session attributes
        attributes.put("clientIP", request.getRemoteAddress());

        return true; // Continue handshake
    }

    @Override
    public void afterHandshake(
            ServerHttpRequest request,
            ServerHttpResponse response,
            WebSocketHandler wsHandler,
            Exception exception) {

        if (exception != null) {
            log.error("❌ WebSocket handshake failed: {}", exception.getMessage(), exception);
        } else {
            log.info("✅ WebSocket handshake completed successfully");
        }

    }
}
