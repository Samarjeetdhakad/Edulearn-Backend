package com.edulearn.notification.client;

import com.edulearn.notification.dto.UserProfileResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.List;

@FeignClient(name = "auth-service")
public interface AuthClient {

    @GetMapping("/api/v1/auth/profile/{userId}")
    UserProfileResponse getProfile(@PathVariable("userId") Integer userId);

    @GetMapping("/api/v1/auth/users")
    List<UserProfileResponse> getAllUsers();

    @GetMapping("/api/v1/auth/users/role/{role}")
    List<UserProfileResponse> getUsersByRole(@PathVariable("role") String role);
}
