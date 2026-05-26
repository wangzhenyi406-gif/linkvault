package com.portfolio.linkvault.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.portfolio.linkvault.entity.DailyStats;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface DailyStatsMapper extends BaseMapper<DailyStats> {

    @Select("SELECT stat_date, click_count FROM daily_stats WHERE link_id = #{linkId} ORDER BY stat_date DESC LIMIT 30")
    List<DailyStats> recentStatsByLinkId(Long linkId);
}
