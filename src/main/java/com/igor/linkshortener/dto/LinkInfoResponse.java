package com.igor.linkshortener.dto;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder(toBuilder = true)
public record LinkInfoResponse(
        UUID id,
        String shortLink,
        Long openingCount,
        String link,
        LocalDateTime endTime,
        String description,
        Boolean active
) {
}
