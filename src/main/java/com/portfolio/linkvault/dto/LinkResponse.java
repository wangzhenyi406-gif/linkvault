package com.portfolio.linkvault.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class LinkResponse {
    private Long id;
    private String originalUrl;
    private String shortUrl;
    private String shortCode;
    private String alias;
    private LocalDateTime createdAt;
    private Boolean isActive;
    private Long clickCount;
}
