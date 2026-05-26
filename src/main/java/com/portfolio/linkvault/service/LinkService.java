package com.portfolio.linkvault.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.portfolio.linkvault.dto.CreateLinkRequest;
import com.portfolio.linkvault.dto.LinkResponse;
import com.portfolio.linkvault.dto.PageResponse;
import com.portfolio.linkvault.entity.Link;
import com.portfolio.linkvault.exception.LinkNotFoundException;
import com.portfolio.linkvault.exception.ShortCodeConflictException;
import com.portfolio.linkvault.mapper.LinkMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class LinkService {

    private final LinkMapper linkMapper;
    private final StringRedisTemplate redisTemplate;

    @Value("${app.base-url}")
    private String baseUrl;

    private static final String CACHE_PREFIX = "link:";
    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    public LinkResponse createLink(CreateLinkRequest request) {
        String shortCode = request.getAlias() != null ? request.getAlias() : generateShortCode();

        if (request.getAlias() != null) {
            Long existing = linkMapper.selectCount(
                new LambdaQueryWrapper<Link>().eq(Link::getShortCode, shortCode));
            if (existing > 0) {
                throw new ShortCodeConflictException("Alias '" + shortCode + "' is already taken");
            }
        }

        Link link = new Link();
        link.setOriginalUrl(request.getUrl());
        link.setShortCode(shortCode);
        link.setAlias(request.getAlias());
        link.setCreatedAt(LocalDateTime.now());
        link.setIsActive(true);
        link.setClickCount(0L);
        linkMapper.insert(link);

        cacheLink(shortCode, link.getId());
        return toResponse(link);
    }

    public Link findByShortCode(String shortCode) {
        String cached = redisTemplate.opsForValue().get(CACHE_PREFIX + shortCode);
        if (cached != null) {
            Long linkId = Long.parseLong(cached);
            Link link = linkMapper.selectById(linkId);
            if (link != null && link.getIsActive()) {
                return link;
            }
        }

        Link link = linkMapper.selectOne(
            new LambdaQueryWrapper<Link>()
                .eq(Link::getShortCode, shortCode)
                .eq(Link::getIsActive, true));
        if (link == null) {
            throw new LinkNotFoundException("Short link not found: " + shortCode);
        }
        cacheLink(shortCode, link.getId());
        return link;
    }

    public PageResponse<LinkResponse> listLinks(int page, int size) {
        Page<Link> pageParam = new Page<>(page, size);
        Page<Link> result = linkMapper.selectPage(pageParam,
            new LambdaQueryWrapper<Link>()
                .orderByDesc(Link::getCreatedAt));
        return PageResponse.of(
            result.getRecords().stream().map(this::toResponse).toList(),
            result.getTotal(), page, size);
    }

    public void toggleActive(Long id) {
        Link link = linkMapper.selectById(id);
        if (link == null) throw new LinkNotFoundException("Link not found: " + id);
        link.setIsActive(!link.getIsActive());
        linkMapper.updateById(link);
        evictCache(link.getShortCode());
    }

    public void deleteLink(Long id) {
        Link link = linkMapper.selectById(id);
        if (link == null) throw new LinkNotFoundException("Link not found: " + id);
        linkMapper.deleteById(id);
        evictCache(link.getShortCode());
    }

    private String generateShortCode() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            sb.append(CHARACTERS.charAt(RANDOM.nextInt(CHARACTERS.length())));
        }
        String code = sb.toString();
        Long existing = linkMapper.selectCount(
            new LambdaQueryWrapper<Link>().eq(Link::getShortCode, code));
        if (existing > 0) return generateShortCode();
        return code;
    }

    private void cacheLink(String shortCode, Long linkId) {
        redisTemplate.opsForValue().set(CACHE_PREFIX + shortCode, String.valueOf(linkId), 24, TimeUnit.HOURS);
    }

    private void evictCache(String shortCode) {
        redisTemplate.delete(CACHE_PREFIX + shortCode);
    }

    private LinkResponse toResponse(Link link) {
        LinkResponse resp = new LinkResponse();
        resp.setId(link.getId());
        resp.setOriginalUrl(link.getOriginalUrl());
        resp.setShortUrl(baseUrl + "/" + link.getShortCode());
        resp.setShortCode(link.getShortCode());
        resp.setAlias(link.getAlias());
        resp.setCreatedAt(link.getCreatedAt());
        resp.setIsActive(link.getIsActive());
        resp.setClickCount(link.getClickCount());
        return resp;
    }
}
