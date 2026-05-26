package com.portfolio.linkvault.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("click_events")
public class ClickEvent {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long linkId;
    private String ip;
    private String userAgent;
    private String referer;
    private LocalDateTime clickedAt;
}
