package com.igor.linkshortener.service;

import com.igor.linkshortener.dto.CreateShortLinkRequest;
import com.igor.linkshortener.dto.FilterLinkInfoRequest;
import com.igor.linkshortener.dto.LinkInfoResponse;
import com.igor.linkshortener.dto.UpdateShortLinkRequest;

import java.util.List;
import java.util.UUID;

public interface LinkInfoService {
    LinkInfoResponse createLinkInfo(CreateShortLinkRequest request);

    LinkInfoResponse getByShortLink(String shortLink);

    List<LinkInfoResponse> findByFilter(FilterLinkInfoRequest request);

    void deleteById(UUID id);

    LinkInfoResponse updateLinkInfo(UpdateShortLinkRequest request);

    void deleteExpiredLinks();
}
