package com.igor.linkshortener.dto;
import com.igor.linkshortener.validation.ValidUUID;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder(toBuilder = true)
public record UpdateShortLinkRequest(

        @ValidUUID
        @NotNull(message = "id не может быть null")
        String id,
        @Pattern(regexp = "^http[s]?://.+\\..+$", message = "Некорректный формат ссылки")
        String link,
        @Future(message = "Время окончания активности должно быть в будущем")
        LocalDateTime endTime,
        String description,
        Boolean active
) {
}