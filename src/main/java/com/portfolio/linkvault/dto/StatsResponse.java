package com.portfolio.linkvault.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class StatsResponse {
    private Long totalClicks;
    private List<DailyStat> dailyStats;
    private Map<String, Long> topReferers;
    private Map<String, Long> topUserAgents;

    @Data
    public static class DailyStat {
        private String date;
        private Long clicks;
    }
}
