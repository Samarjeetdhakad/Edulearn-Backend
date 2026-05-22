package com.edulearn.discussion.client;

import com.edulearn.discussion.dto.SendNotificationRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "notification-service")
public interface NotificationClient {

    @PostMapping("/v1/notifications/send")
    Map<String, String> sendNotification(@RequestBody SendNotificationRequest request);
}
