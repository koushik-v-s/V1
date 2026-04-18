package com.example.notification.orchestrator_bad;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BadController {

    @Autowired
    private NotificationManager manager;

    @PostMapping("/api/v1/bad-dispatch")
    public String dispatch(@RequestParam String userId, @RequestParam String message, @RequestParam String type, @RequestParam int priority) {
        manager.processNotification(userId, message, type, priority);
        return "Dispatched";
    }
}
