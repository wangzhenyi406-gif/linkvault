package com.portfolio.linkvault.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;

@Data
@TableName("daily_stats")
public class DailyStats {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long linkId;
    private LocalDate statDate;
    private Integer clickCount;
}
