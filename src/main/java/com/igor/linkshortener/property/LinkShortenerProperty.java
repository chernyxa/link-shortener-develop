package com.igor.linkshortener.property;

import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Validated
@ConfigurationProperties("link-shortener")
public record LinkShortenerProperty(

        @Min(value = 8, message = "Длина короткой ссылки не может быть меньше 8")
        Integer shortLinkLength,
        Scheduler scheduler,
        AccessGroups accessGroups
) {
    public record Scheduler(

            DeleteExpiredLinksJob deleteExpiredLinksJob

    ) {
    }

    public record DeleteExpiredLinksJob(

            @Min(value = 1, message = "Срок действия ссылки не может быть меньше 1 дня")
            Integer expirationDays

    ) {
    }

    public record AccessGroups(

            List<String> edit,
            List<String> read
    ) {
    }

}