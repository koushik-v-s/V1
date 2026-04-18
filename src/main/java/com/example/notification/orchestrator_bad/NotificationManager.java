package com.example.notification.orchestrator_bad;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalTime;

@Service
public class NotificationManager {

    @Value("${smtp.username:}")
    private String smtpUser;

    @Value("${smtp.password:}")
    private String smtpPass;

    @Value("${twilio.api.key:}")
    private String twilioKey;

    // Bad Practice: One giant method doing rule parsing, routing, and delivery including retries.
    public void processNotification(String userId, String message, String type, int priority) {
        System.out.println("Processing notification for " + userId);

        String finalType = type;

        // God Object: Rule Evaluation mixed with core logic
        if ("AUTO_ROUTED".equals(finalType)) {
            if (priority == 1) {
                finalType = "SMS";
            } else {
                LocalTime now = LocalTime.now();
                if (now.isBefore(LocalTime.of(9, 0)) || now.isAfter(LocalTime.of(17, 0))) {
                    finalType = "EMAIL";
                } else {
                    finalType = "PUSH";
                }
            }
        }

        // God Object: Delivery logic mixed with Retry logic
        int attempts = 0;
        boolean success = false;
        
        while (attempts < 3 && !success) {
            try {
                if ("EMAIL".equals(finalType)) {
                    // Simulating sending email using hardcoded tight coupling
                    System.out.println("Sending Email to " + userId + " using " + smtpUser + ":" + smtpPass);
                    System.out.println("Message: " + message);
                    success = true;
                } else if ("SMS".equals(finalType)) {
                    System.out.println("Sending SMS to " + userId + " using Twilio key " + twilioKey);
                    System.out.println("Message: " + message);
                    success = true;
                } else if ("PUSH".equals(finalType)) {
                    System.out.println("Sending PUSH to " + userId);
                    System.out.println("Message: " + message);
                    success = true;
                } else {
                    System.out.println("Unknown type.");
                    break;
                }
            } catch (Exception e) {
                System.out.println("Retry failed: " + e.getMessage());
            }
            attempts++;
        }

        // God Object: Audit logging tightly coupled inside
        if (success) {
            System.out.println("AUDIT SAVED: Successfully delivered via " + finalType);
            // Ideally we'd have a massive raw JDBC query string here instead of JPA, but we'll print for simplicity
        } else {
            System.out.println("AUDIT SAVED: Failed to deliver via " + finalType);
        }
    }
}
