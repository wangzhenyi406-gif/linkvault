package com.portfolio.linkvault.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.portfolio.linkvault.entity.ClickEvent;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;
import java.util.Map;

@Mapper
public interface ClickEventMapper extends BaseMapper<ClickEvent> {

    @Select("SELECT referer, COUNT(*) as count FROM click_events WHERE link_id = #{linkId} AND referer IS NOT NULL GROUP BY referer ORDER BY count DESC LIMIT 10")
    List<Map<String, Object>> topReferersByLinkId(Long linkId);

    @Select("SELECT user_agent, COUNT(*) as count FROM click_events WHERE link_id = #{linkId} GROUP BY user_agent ORDER BY count DESC LIMIT 10")
    List<Map<String, Object>> topUserAgentsByLinkId(Long linkId);
}
