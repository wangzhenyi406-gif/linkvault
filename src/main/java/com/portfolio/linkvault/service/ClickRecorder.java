package com.portfolio.linkvault.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.portfolio.linkvault.entity.ClickEvent;
import com.portfolio.linkvault.entity.DailyStats;
import com.portfolio.linkvault.entity.Link;
import com.portfolio.linkvault.mapper.ClickEventMapper;
import com.portfolio.linkvault.mapper.DailyStatsMapper;
import com.portfolio.linkvault.mapper.LinkMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ClickRecorder {

    private final ClickEventMapper clickEventMapper;
    private final DailyStatsMapper dailyStatsMapper;
    private final LinkMapper linkMapper;

    @Async
    @Transactional
    public void recordClick(Link link, String ip, String userAgent, String referer) {
        // Record click event
        ClickEvent event = new ClickEvent();
        event.setLinkId(link.getId());
        event.setIp(ip);
        event.setUserAgent(userAgent);
        event.setReferer(referer);
        event.setClickedAt(LocalDateTime.now());
        clickEventMapper.insert(event);

        // Update daily stats (upsert)
        LocalDate today = LocalDate.now();
        DailyStats existing = dailyStatsMapper.selectOne(
            new LambdaQueryWrapper<DailyStats>()
                .eq(DailyStats::getLinkId, link.getId())
                .eq(DailyStats::getStatDate, today));
        if (existing != null) {
            existing.setClickCount(existing.getClickCount() + 1);
            dailyStatsMapper.updateById(existing);
        } else {
            DailyStats stats = new DailyStats();
            stats.setLinkId(link.getId());
            stats.setStatDate(today);
            stats.setClickCount(1);
            dailyStatsMapper.insert(stats);
        }

        // Increment total click count on link
        link.setClickCount(link.getClickCount() + 1);
        linkMapper.updateById(link);
    }
}
