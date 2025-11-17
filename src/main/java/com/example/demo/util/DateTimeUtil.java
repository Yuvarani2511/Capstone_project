package com.example.demo.util;

import java.time.Duration;
import java.time.LocalDateTime;

public class DateTimeUtil {

    // Calculates remaining time in seconds between given time and now.
    public static long getSecondsRemaining(LocalDateTime futureTime) {
        LocalDateTime now = LocalDateTime.now();
        if (futureTime.isBefore(now)) {
            return 0;
        }
        Duration duration = Duration.between(now, futureTime);
        return duration.getSeconds();
    }

    // Calculates SLA breach flag color based on remaining seconds.
    // Green > 3600 s, Yellow 1800-3600 s, Red < 1800 s for example
    public static String slaFlagColor(long secondsRemaining) {
        if (secondsRemaining > 3600) {
            return "GREEN";
        } else if (secondsRemaining > 1800) {
            return "YELLOW";
        } else {
            return "RED";
        }
    }
}
