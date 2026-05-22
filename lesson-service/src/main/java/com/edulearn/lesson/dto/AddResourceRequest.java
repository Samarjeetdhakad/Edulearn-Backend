package com.edulearn.lesson.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AddResourceRequest {

    @NotBlank(message = "Resource name is required")
    private String name;

    private String fileUrl;

    private String fileType;

    private Long sizeKb;
}