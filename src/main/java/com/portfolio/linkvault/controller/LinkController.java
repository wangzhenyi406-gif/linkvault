package com.portfolio.linkvault.controller;

import com.portfolio.linkvault.dto.CreateLinkRequest;
import com.portfolio.linkvault.dto.LinkResponse;
import com.portfolio.linkvault.dto.PageResponse;
import com.portfolio.linkvault.entity.Link;
import com.portfolio.linkvault.service.ClickRecorder;
import com.portfolio.linkvault.service.LinkService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@Tag(name = "Link Management", description = "CRUD operations for short links")
public class LinkController {

    private final LinkService linkService;
    private final ClickRecorder clickRecorder;

    @PostMapping("/api/links")
    @Operation(summary = "Create a short link")
    public ResponseEntity<LinkResponse> createLink(@Valid @RequestBody CreateLinkRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(linkService.createLink(request));
    }

    @GetMapping("/api/links")
    @Operation(summary = "List all links with pagination")
    public ResponseEntity<PageResponse<LinkResponse>> listLinks(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(linkService.listLinks(page, size));
    }

    @PutMapping("/api/links/{id}/toggle")
    @Operation(summary = "Toggle link active status")
    public ResponseEntity<Void> toggleLink(@PathVariable Long id) {
        linkService.toggleActive(id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/api/links/{id}")
    @Operation(summary = "Delete a link")
    public ResponseEntity<Void> deleteLink(@PathVariable Long id) {
        linkService.deleteLink(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{shortCode}")
    @Operation(summary = "Redirect to original URL")
    public ResponseEntity<Void> redirect(@PathVariable String shortCode, HttpServletRequest request) {
        Link link = linkService.findByShortCode(shortCode);
        clickRecorder.recordClick(
            link,
            request.getRemoteAddr(),
            request.getHeader("User-Agent"),
            request.getHeader("Referer"));
        return ResponseEntity.status(HttpStatus.FOUND)
            .header("Location", link.getOriginalUrl())
            .build();
    }

    @GetMapping("/api/links/check/{shortCode}")
    @Operation(summary = "Check if short code is available")
    public ResponseEntity<Map<String, Boolean>> checkAvailability(@PathVariable String shortCode) {
        try {
            linkService.findByShortCode(shortCode);
            return ResponseEntity.ok(Map.of("available", false));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("available", true));
        }
    }
}
