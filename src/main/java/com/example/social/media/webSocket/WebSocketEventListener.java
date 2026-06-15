package com.example.social.media.webSocket;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.web.socket.messaging.SessionConnectEvent;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class WebSocketEventListener {

    // Called when a raw STOMP CONNECT frame is received
    @EventListener
    public void handleWebSocketConnectListener(SessionConnectEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        String sessionId = accessor.getSessionId();

        log.info("🟢 STOMP CONNECT frame received. Session ID: {}", sessionId);

        // Log all headers from the CONNECT frame
        for (Map.Entry<String, List<String>> entry : accessor.toNativeHeaderMap().entrySet()) {
            log.info("   ↳ Header [{}] = {}", entry.getKey(), entry.getValue());
        }

        String login = accessor.getFirstNativeHeader("login");
        String acceptVersion = accessor.getFirstNativeHeader("accept-version");
        String heartbeat = accessor.getFirstNativeHeader("heart-beat");

        log.info("🔹 Parsed CONNECT headers -> login: {}, accept-version: {}, heart-beat: {}",
                login, acceptVersion, heartbeat);
    }

    // Called once the STOMP handshake is fully established
    @EventListener
    public void handleWebSocketConnectedListener(SessionConnectedEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        log.info("✅ STOMP CONNECTED event confirmed for session: {}", accessor.getSessionId());
    }

    // Called when the WebSocket session disconnects
    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        log.warn("🔴 STOMP DISCONNECT event for session: {}", accessor.getSessionId());
    }
}
