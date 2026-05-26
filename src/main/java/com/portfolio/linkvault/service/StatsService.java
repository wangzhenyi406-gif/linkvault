package com.portfolio.linkvault.service;

import com.portfolio.linkvault.dto.StatsResponse;
import com.portfolio.linkvault.entity.DailyStats;
import com.portfolio.linkvault.mapper.ClickEventMapper;
import com.portfolio.linkvault.mapper.DailyStatsMapper;
import com.portfolio.linkvault.mapper.LinkMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatsService {

    private final LinkMapper linkMapper;
    private final ClickEventMapper clickEventMapper;
    private final DailyStatsMapper dailyStatsMapper;

    public StatsResponse getStats(Long linkId) {
        StatsResponse stats = new StatsResponse();
        stats.setTotalClicks(getTotalClicks(linkId));
        stats.setDailyStats(getDailyStats(linkId));
        stats.setTopReferers(getTopReferers(linkId));
        stats.setTopUserAgents(getTopUserAgents(linkId));
        return stats;
    }

    private Long getTotalClicks(Long linkId) {
        var link = linkMapper.selectById(linkId);
        return link != null ? link.getClickCount() : 0L;
    }

    private List<StatsResponse.DailyStat> getDailyStats(Long linkId) {
        return dailyStatsMapper.recentStatsByLinkId(linkId).stream()
            .map(ds -> {
                StatsResponse.DailyStat stat = new StatsResponse.DailyStat();
                stat.setDate(ds.getStatDate().toString());
                stat.setClicks(ds.getClickCount().longValue());
                return stat;
            })
            .collect(Collectors.toList());
    }

    private Map<String, Long> getTopReferers(Long linkId) {
        List<Map<String, Object>> rows = clickEventMapper.topReferersByLinkId(linkId);
        Map<String, Long> result = new LinkedHashMap<>();
        for (Map<String, Object> row : rows) {
            result.put((String) row.get("referer"), ((Number) row.get("count")).longValue());
        }
        return result;
    }

    private Map<String, Long> getTopUserAgents(Long linkId) {
        List<Map<String, Object>> rows = clickEventMapper.topUserAgentsByLinkId(linkId);
        Map<String, Long> result = new LinkedHashMap<>();
        for (Map<String, Object> row : rows) {
            result.put((String) row.get("user_agent"), ((Number) row.get("count")).longValue());
        }
        return result;
    }
}
