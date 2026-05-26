package com.portfolio.linkvault.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.portfolio.linkvault.dto.CreateLinkRequest;
import com.portfolio.linkvault.dto.LinkResponse;
import com.portfolio.linkvault.entity.Link;
import com.portfolio.linkvault.exception.LinkNotFoundException;
import com.portfolio.linkvault.exception.ShortCodeConflictException;
import com.portfolio.linkvault.mapper.LinkMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LinkServiceTest {

    @Mock
    private LinkMapper linkMapper;

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOps;

    @InjectMocks
    private LinkService linkService;

    @Test
    void createLink_withUrl_shouldReturnResponse() {
        when(redisTemplate.opsForValue()).thenReturn(valueOps);
        when(linkMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(linkMapper.insert(any(Link.class))).thenAnswer(invocation -> {
            Link link = invocation.getArgument(0);
            link.setId(1L);
            return 1;
        });

        CreateLinkRequest req = new CreateLinkRequest();
        req.setUrl("https://example.com");

        LinkResponse resp = linkService.createLink(req);

        assertNotNull(resp.getShortCode());
        assertEquals("https://example.com", resp.getOriginalUrl());
        assertEquals(1L, resp.getId());
        verify(linkMapper).insert(any(Link.class));
    }

    @Test
    void createLink_withDuplicateAlias_shouldThrow() {
        when(linkMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);

        CreateLinkRequest req = new CreateLinkRequest();
        req.setUrl("https://example.com");
        req.setAlias("my-link");

        assertThrows(ShortCodeConflictException.class, () -> linkService.createLink(req));
    }

    @Test
    void findByShortCode_withCache_shouldReturnLink() {
        when(redisTemplate.opsForValue()).thenReturn(valueOps);
        when(valueOps.get("link:abc123")).thenReturn("1");

        Link link = new Link();
        link.setId(1L);
        link.setShortCode("abc123");
        link.setIsActive(true);
        when(linkMapper.selectById(1L)).thenReturn(link);

        Link result = linkService.findByShortCode("abc123");
        assertEquals("abc123", result.getShortCode());
    }

    @Test
    void findByShortCode_notFound_shouldThrow() {
        when(redisTemplate.opsForValue()).thenReturn(valueOps);
        when(valueOps.get("link:xyz")).thenReturn(null);
        when(linkMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        assertThrows(LinkNotFoundException.class, () -> linkService.findByShortCode("xyz"));
    }

    @Test
    void deleteLink_shouldRemoveFromDb() {
        Link link = new Link();
        link.setId(1L);
        link.setShortCode("abc123");
        when(linkMapper.selectById(1L)).thenReturn(link);
        when(redisTemplate.opsForValue()).thenReturn(valueOps);

        linkService.deleteLink(1L);
        verify(linkMapper).deleteById(1L);
    }

    @Test
    void deleteLink_notFound_shouldThrow() {
        when(linkMapper.selectById(999L)).thenReturn(null);
        assertThrows(LinkNotFoundException.class, () -> linkService.deleteLink(999L));
    }
}
