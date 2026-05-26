package com.portfolio.linkvault.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateLinkRequest {
    @NotBlank(message = "URL is required")
    private String url;

    @Size(max = 50, message = "Alias must be at most 50 characters")
    private String alias;
}
