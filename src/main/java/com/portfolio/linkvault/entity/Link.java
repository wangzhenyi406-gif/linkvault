package com.portfolio.linkvault.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("links")
public class Link {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String originalUrl;
    private String shortCode;
    private String alias;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    private Boolean isActive;
    private Long clickCount;
}
