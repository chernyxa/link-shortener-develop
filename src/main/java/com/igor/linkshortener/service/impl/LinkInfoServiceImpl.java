package com.igor.linkshortener.service.impl;

import com.igor.linkshortener.dto.*;
import com.igor.linkshortener.exception.ShortLinkNotFoundException;
import com.igor.linkshortener.mapper.LinkInfoMapper;
import com.igor.linkshortener.model.LinkInfo;
import com.igor.linkshortener.property.LinkShortenerProperty;
import com.igor.linkshortener.repository.LinkInfoRepository;
import com.igor.linkshortener.service.LinkInfoService;
import com.igor.linkshortener.util.RandomStringGenerator;
import com.igor.loggingstarter.annotation.LogExecutionTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class LinkInfoServiceImpl implements LinkInfoService {

    private final LinkInfoRepository linkInfoRepository;
    private final LinkInfoMapper linkInfoMapper;
    private final LinkShortenerProperty linkShortenerProperty;
    private final RandomStringGenerator randomStringGenerator;

    @Override
    @LogExecutionTime
    public LinkInfoResponse createLinkInfo(CreateShortLinkRequest request) {
        String shortLink = randomStringGenerator.generate(linkShortenerProperty.shortLinkLength());

        LinkInfo linkInfo = linkInfoMapper.toLinkInfo(request, shortLink);
        LinkInfo response = linkInfoRepository.save(linkInfo);

        return linkInfoMapper.toResponse(response);
    }

    @Override
    @LogExecutionTime
    public LinkInfoResponse getByShortLink(String shortLink) {
        LinkInfo linkInfo = linkInfoRepository.findActiveShortLink(shortLink, LocalDateTime.now())
                .orElseThrow(() -> new ShortLinkNotFoundException(String.format(
                        "Короткая ссылка %s не найдена, не активна или истекло время её действия", shortLink)));

        linkInfoRepository.incrementOpeningCountByShortLink(shortLink);

        return linkInfoMapper.toResponse(linkInfo);
    }

    @Override
    @LogExecutionTime
    public List<LinkInfoResponse> findByFilter(FilterLinkInfoRequest request) {
        PageableRequest page = request.getPage();

        Pageable pageable = mapPageable(page);

        List<LinkInfo> linkInfos = linkInfoRepository.findByFilter(request.getLinkPart(), request.getEndTimeFrom(),
                request.getEndTimeTo(), request.getDescriptionPart(), request.getActive(), pageable);

        return linkInfoMapper.toResponse(linkInfos);
    }

    @Override
    @LogExecutionTime
    public void deleteById(UUID id) {
        linkInfoRepository.deleteById(id);
    }

    @Override
    @LogExecutionTime
    public LinkInfoResponse updateLinkInfo(UpdateShortLinkRequest request) {
        LinkInfo linkInfo = linkInfoRepository.findById(UUID.fromString(request.id()))
                .orElseThrow(() -> new ShortLinkNotFoundException(String.format(
                        "Короткая ссылка по id %s не найдена", request.id())));

        if (request.link() != null) {
            linkInfo.setLink(request.link());
        }
        if (request.description() != null) {
            linkInfo.setDescription(request.description());
        }
        if (request.active() != null) {
            linkInfo.setActive(request.active());
        }
        linkInfo.setEndTime(request.endTime());

        LinkInfo response = linkInfoRepository.save(linkInfo);

        return linkInfoMapper.toResponse(response);
    }

    @Override
    public void deleteExpiredLinks() {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(linkShortenerProperty
                .scheduler()
                .deleteExpiredLinksJob()
                .expirationDays());

        int deletedCount = linkInfoRepository.deleteExpiredLinks(cutoffDate);
        log.info("Удалено {} истекших ссылок", deletedCount);
    }

    private Pageable mapPageable(PageableRequest page) {
        List<Sort.Order> sorts = page.getSorts().stream()
                .map(sort -> new Sort.Order(
                        Sort.Direction.valueOf(sort.getDirection()),
                        sort.getField()
                ))
                .toList();

        return PageRequest.of(page.getNumber() - 1, page.getSize(), Sort.by(sorts));
    }
}
