package com.igor.linkshortener.controller;

import com.igor.linkshortener.dto.CreateShortLinkRequest;
import com.igor.linkshortener.dto.FilterLinkInfoRequest;
import com.igor.linkshortener.dto.LinkInfoResponse;
import com.igor.linkshortener.dto.UpdateShortLinkRequest;
import com.igor.linkshortener.dto.common.CommonRequest;
import com.igor.linkshortener.dto.common.CommonResponse;
import com.igor.linkshortener.service.LinkInfoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/link-infos")
public class LinkInfoController {

    private final LinkInfoService linkInfoService;

    @PostMapping
    @PreAuthorize("@accessChecker.canEdit(authentication)")
    public CommonResponse<LinkInfoResponse> createLinkInfo(@RequestBody @Valid CommonRequest<CreateShortLinkRequest> request) {
        LinkInfoResponse response = linkInfoService.createLinkInfo(request.getBody());

        return CommonResponse.<LinkInfoResponse>builder()
                .id(UUID.randomUUID())
                .body(response)
                .build();
    }

    @PatchMapping
    @PreAuthorize("@accessChecker.canEdit(authentication)")
    public CommonResponse<Object> updateLinkInfo(@RequestBody @Valid CommonRequest<UpdateShortLinkRequest> request) {
        LinkInfoResponse response = linkInfoService.updateLinkInfo(request.getBody());

        return CommonResponse.builder()
                .id(UUID.randomUUID())
                .body(response)
                .build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@accessChecker.canEdit(authentication)")
    public CommonResponse<Void> deleteLinkInfo(@PathVariable UUID id) {
        linkInfoService.deleteById(id);

        return CommonResponse.<Void>builder()
                .id(UUID.randomUUID())
                .build();
    }

    @PostMapping("/filter")
    @PreAuthorize("@accessChecker.canRead(authentication)")
    public CommonResponse<List<LinkInfoResponse>> getByFilter(@RequestBody @Valid CommonRequest<FilterLinkInfoRequest> request) {
        List<LinkInfoResponse> response = linkInfoService.findByFilter(request.getBody());

        return CommonResponse.<List<LinkInfoResponse>>builder()
                .id(UUID.randomUUID())
                .body(response)
                .build();
    }
}
