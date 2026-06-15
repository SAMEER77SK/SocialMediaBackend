package com.example.social.media.ip;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Configuration;

@Configuration
public class IpUtils {


    public static String extractClientIP(HttpServletRequest request) {
        String xf = request.getHeader("X-Forwarded-For");
        if (xf != null && !xf.isEmpty()) return xf.split(",")[0].trim();

        String xr = request.getHeader("X-Real-IP");
        if (xr != null && !xr.isEmpty()) return xr;

        return request.getRemoteAddr();
    }

}
