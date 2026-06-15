package com.example.social.media.webSocket;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

@Component
@Slf4j
public class WebSocketSessionListeners {

    /**
     * Listener for SessionDisconnectEvent. This fires whenever a STOMP session
     * ends, which includes network errors, client closing the connection,
     * or a failed connection attempt (handshake failure, timeout).
     */
    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        String sessionId = accessor.getSessionId();
        log.info("hello");
        // ⚠️ CRITICAL INFORMATION: The reason the session was closed
        String closeReason = event.getCloseStatus().getReason();

        log.warn("🔴 WebSocket DISCONNECT or Session Termination. Session ID: {}", sessionId);
        log.warn("   ↳ Close Status: [{}] - {}", event.getCloseStatus().getCode(), closeReason);

        // Log the user (if authenticated) and any relevant headers
        String user = accessor.getUser() != null ? accessor.getUser().getName() : "Anonymous/Unauthenticated";
        log.info("   ↳ User: {}", user);

        // If the close reason is '1006' (Abnormal closure), it often points to a
        // network issue or a failure during the initial connection phase.

    }
}