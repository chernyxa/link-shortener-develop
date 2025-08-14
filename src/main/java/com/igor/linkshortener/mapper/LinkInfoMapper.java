package com.igor.linkshortener.mapper;

import com.igor.linkshortener.dto.CreateShortLinkRequest;
import com.igor.linkshortener.dto.LinkInfoResponse;
import com.igor.linkshortener.model.LinkInfo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface LinkInfoMapper {
    LinkInfoResponse toResponse(LinkInfo linkInfo);

    List<LinkInfoResponse> toResponse(List<LinkInfo> linkInfos);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "openingCount", constant = "0L")
    LinkInfo toLinkInfo(CreateShortLinkRequest request, String shortLink);
}
