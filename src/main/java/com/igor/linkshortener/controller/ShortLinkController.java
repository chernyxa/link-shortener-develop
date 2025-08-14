package com.igor.linkshortener.controller;

import com.igor.linkshortener.dto.LinkInfoResponse;
import com.igor.linkshortener.exception.ShortLinkNotFoundException;
import com.igor.linkshortener.service.LinkInfoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/short-link")
@RequiredArgsConstructor
public class ShortLinkController {

    private final LinkInfoService linkInfoService;
    private final String notFoundPage;

    @GetMapping("/{shortLink}")
    public ResponseEntity<String> getByShortLink(@PathVariable String shortLink) {
        try {
            LinkInfoResponse linkInfoResponse = linkInfoService.getByShortLink(shortLink);
            return ResponseEntity
                    .status(HttpStatus.TEMPORARY_REDIRECT)
                    .header(HttpHeaders.LOCATION, linkInfoResponse.link())
                    .build();
        } catch (ShortLinkNotFoundException ex) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .contentType(MediaType.TEXT_HTML)
                    .body(notFoundPage);
        }
    }
}
