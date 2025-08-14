package com.igor.linkshortener.scheduler;

import com.igor.linkshortener.service.LinkInfoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class LinkShortenerScheduler {

    private final LinkInfoService linkInfoService;

    @Async("deleteExpiredLinksExecutor")
    @Scheduled(cron = "${link-shortener.scheduler.delete-expired-links-job.cron}")
    @SchedulerLock(name = "deleteExpiredLinks", lockAtLeastFor = "15s", lockAtMostFor = "2m")
    public void deleteExpiredLinks() {
        log.info("Старт джобы: deleteExpiredLinks");
        linkInfoService.deleteExpiredLinks();
        log.info("Финиш джобы: deleteExpiredLinks");
    }
}
