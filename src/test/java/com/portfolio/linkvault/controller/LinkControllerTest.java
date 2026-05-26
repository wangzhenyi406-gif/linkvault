package com.portfolio.linkvault.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.portfolio.linkvault.dto.CreateLinkRequest;
import com.portfolio.linkvault.dto.LinkResponse;
import com.portfolio.linkvault.dto.PageResponse;
import com.portfolio.linkvault.entity.Link;
import com.portfolio.linkvault.exception.LinkNotFoundException;
import com.portfolio.linkvault.service.ClickRecorder;
import com.portfolio.linkvault.service.LinkService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.bean.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(LinkController.class)
class LinkControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private LinkService linkService;

    @MockBean
    private ClickRecorder clickRecorder;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createLink_shouldReturn201() throws Exception {
        CreateLinkRequest req = new CreateLinkRequest();
        req.setUrl("https://example.com");

        LinkResponse resp = new LinkResponse();
        resp.setId(1L);
        resp.setOriginalUrl("https://example.com");
        resp.setShortCode("abc123");
        resp.setShortUrl("http://localhost:8080/abc123");
        resp.setCreatedAt(LocalDateTime.now());
        resp.setIsActive(true);
        resp.setClickCount(0L);

        when(linkService.createLink(any(CreateLinkRequest.class))).thenReturn(resp);

        mockMvc.perform(post("/api/links")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.shortCode").value("abc123"));
    }

    @Test
    void createLink_withBlankUrl_shouldReturn400() throws Exception {
        CreateLinkRequest req = new CreateLinkRequest();
        req.setUrl("");

        mockMvc.perform(post("/api/links")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isBadRequest());
    }

    @Test
    void listLinks_shouldReturnPage() throws Exception {
        LinkResponse resp = new LinkResponse();
        resp.setId(1L);
        resp.setShortCode("abc123");

        PageResponse<LinkResponse> page = PageResponse.of(List.of(resp), 1, 1, 10);
        when(linkService.listLinks(1, 10)).thenReturn(page);

        mockMvc.perform(get("/api/links"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.total").value(1))
            .andExpect(jsonPath("$.records[0].shortCode").value("abc123"));
    }

    @Test
    void deleteLink_shouldReturn204() throws Exception {
        mockMvc.perform(delete("/api/links/1"))
            .andExpect(status().isNoContent());
        verify(linkService).deleteLink(1L);
    }

    @Test
    void toggleLink_shouldReturn200() throws Exception {
        mockMvc.perform(put("/api/links/1/toggle"))
            .andExpect(status().isOk());
        verify(linkService).toggleActive(1L);
    }
}
