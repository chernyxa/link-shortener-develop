package com.igor.linkshortener.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder(toBuilder = true)
public record CreateShortLinkRequest(

        @NotEmpty(message = "Ссылка не может быть пустой")
        @Pattern(regexp = "^http[s]?://.+\\..+$", message = "Некорректный формат ссылки")
        String link,
        @Future(message = "Время окончания активности должно быть в будущем")
        LocalDateTime endTime,
        @NotEmpty(message = "Описание не может быть пустым")
        String description,
        @NotNull(message = "Признак активности не может быть пустым")
        Boolean active
) {
}
