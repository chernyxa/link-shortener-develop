package com.igor.linkshortener.controller;

import com.igor.linkshortener.AbstractTest;
import com.igor.linkshortener.model.LinkInfo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpHeaders;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ShortLinkControllerTest extends AbstractTest {

    @Test
    @Transactional
    @DisplayName("Успешный поиск по короткой ссылке")
    void when_shortLink_expect_success() throws Exception {
        String shortLink = "a1b2v3";
        String link = "http://google.com";

        LinkInfo linkInfo = LinkInfo.builder()
                .link(link)
                .shortLink(shortLink)
                .active(true)
                .build();

        linkInfoRepository.save(linkInfo);

        mockMvc.perform(get("/api/v1/short-link/" + shortLink))
                .andExpect(status().isTemporaryRedirect())
                .andExpect(header().string(HttpHeaders.LOCATION, link));

        Mockito.verify(linkInfoRepository)
                .findActiveShortLink(eq(shortLink), any(LocalDateTime.class));
    }
}
