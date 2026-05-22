package com.edulearn.notification.client;

import com.edulearn.notification.dto.CourseResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "course-service")
public interface CourseClient {

    @GetMapping("/v1/courses/{id}")
    CourseResponse getCourseById(@PathVariable("id") Integer id);
}
