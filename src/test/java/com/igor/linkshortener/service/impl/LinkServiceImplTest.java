package com.igor.linkshortener.service.impl;

import com.igor.linkshortener.dto.*;
import com.igor.linkshortener.exception.ShortLinkNotFoundException;
import com.igor.linkshortener.mapper.LinkInfoMapper;
import com.igor.linkshortener.model.LinkInfo;
import com.igor.linkshortener.property.LinkShortenerProperty;
import com.igor.linkshortener.repository.LinkInfoRepository;
import com.igor.linkshortener.util.RandomStringGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LinkServiceImplTest {

    @Mock
    private LinkInfoRepository linkInfoRepository;
    @Mock
    private LinkInfoMapper linkInfoMapper;
    @Mock
    private LinkShortenerProperty linkShortenerProperty;
    @Mock
    private RandomStringGenerator randomStringGenerator;

    @InjectMocks
    private LinkInfoServiceImpl linkInfoService;

    private CreateShortLinkRequest createRequest;
    private LinkInfo savedEntity;
    private LinkInfoResponse mappedResponse;

    @BeforeEach
    void setup() {
        createRequest = CreateShortLinkRequest.builder()
                .link("http://example.com")
                .description("desc")
                .endTime(LocalDateTime.now().plusDays(1))
                .active(true)
                .build();

        savedEntity = LinkInfo.builder()
                .id(UUID.randomUUID())
                .link(createRequest.link())
                .shortLink("abc123")
                .description(createRequest.description())
                .endTime(createRequest.endTime())
                .active(true)
                .openingCount(0L)
                .build();

        mappedResponse = LinkInfoResponse.builder()
                .id(savedEntity.getId())
                .shortLink(savedEntity.getShortLink())
                .openingCount(savedEntity.getOpeningCount())
                .link(savedEntity.getLink())
                .endTime(savedEntity.getEndTime())
                .description(savedEntity.getDescription())
                .active(savedEntity.getActive())
                .build();
    }

    @Test
    void when_createLinkInfo_expectSuccess() {
        when(linkShortenerProperty.shortLinkLength()).thenReturn(6);
        when(randomStringGenerator.generate(anyInt())).thenReturn("abc123");
        when(linkInfoMapper.toLinkInfo(createRequest, "abc123")).thenReturn(savedEntity);
        when(linkInfoRepository.save(savedEntity)).thenReturn(savedEntity);
        when(linkInfoMapper.toResponse(savedEntity)).thenReturn(mappedResponse);

        LinkInfoResponse response = linkInfoService.createLinkInfo(createRequest);

        assertEquals(mappedResponse, response);
        verify(randomStringGenerator).generate(6);
        verify(linkInfoRepository).save(savedEntity);
    }

    @Test
    void when_getByShortLink_existAndActive_expectSuccess() {
        String shortLink = "abc123";
        when(linkInfoRepository.findActiveShortLink(eq(shortLink), any(LocalDateTime.class)))
                .thenReturn(Optional.of(savedEntity));
        when(linkInfoMapper.toResponse(savedEntity)).thenReturn(mappedResponse);

        LinkInfoResponse response = linkInfoService.getByShortLink(shortLink);

        assertEquals(mappedResponse, response);
        verify(linkInfoRepository).incrementOpeningCountByShortLink(shortLink);
    }

    @Test
    void when_getByShortLink_notFound_expectException() {
        String shortLink = "xxx";
        when(linkInfoRepository.findActiveShortLink(eq(shortLink), any(LocalDateTime.class)))
                .thenReturn(Optional.empty());

        ShortLinkNotFoundException ex = assertThrows(
                ShortLinkNotFoundException.class,
                () -> linkInfoService.getByShortLink(shortLink)
        );
        assertTrue(ex.getMessage().contains(shortLink));
    }

    @Test
    void when_findByFilter_expectSuccess() {
        FilterLinkInfoRequest filter = FilterLinkInfoRequest.builder()
                .linkPart("part")
                .endTimeFrom(null)
                .endTimeTo(null)
                .descriptionPart("descPart")
                .active(true)
                .page(new PageableRequest(1, 10, List.of(new SortRequest("field", "ASC"))))
                .build();
        Pageable pageable = PageRequest.of(0, 10, Sort.by(Sort.Direction.ASC, "field"));
        List<LinkInfo> list = List.of(savedEntity);
        List<LinkInfoResponse> responses = List.of(mappedResponse);

        when(linkInfoRepository.findByFilter(
                eq(filter.getLinkPart()), eq(filter.getEndTimeFrom()), eq(filter.getEndTimeTo()),
                eq(filter.getDescriptionPart()), eq(filter.getActive()), eq(pageable)
        )).thenReturn(list);
        when(linkInfoMapper.toResponse(list)).thenReturn(responses);

        List<LinkInfoResponse> result = linkInfoService.findByFilter(filter);

        assertEquals(responses, result);
    }

    @Test
    void when_deleteById_expectRepositoryCall() {
        UUID id = UUID.randomUUID();
        linkInfoService.deleteById(id);
        verify(linkInfoRepository).deleteById(id);
    }

    @Test
    void when_updateLinkInfo_allFieldsProvided_expectSuccess() {
        UpdateShortLinkRequest req = UpdateShortLinkRequest.builder()
                .id(savedEntity.getId().toString())
                .link("http://new.com")
                .description("newDesc")
                .active(false)
                .endTime(LocalDateTime.now().plusDays(2))
                .build();
        when(linkInfoRepository.findById(savedEntity.getId()))
                .thenReturn(Optional.of(savedEntity));

        savedEntity.setLink(req.link());
        savedEntity.setDescription(req.description());
        savedEntity.setActive(req.active());
        savedEntity.setEndTime(req.endTime());
        when(linkInfoRepository.save(savedEntity)).thenReturn(savedEntity);
        when(linkInfoMapper.toResponse(savedEntity)).thenReturn(mappedResponse);

        LinkInfoResponse resp = linkInfoService.updateLinkInfo(req);

        assertEquals(mappedResponse, resp);
        verify(linkInfoRepository).save(savedEntity);
    }

    @Test
    void when_updateLinkInfo_notFound_expectException() {
        UpdateShortLinkRequest req = UpdateShortLinkRequest.builder()
                .id(UUID.randomUUID().toString())
                .build();
        when(linkInfoRepository.findById(any(UUID.class)))
                .thenReturn(Optional.empty());

        ShortLinkNotFoundException ex = assertThrows(
                ShortLinkNotFoundException.class,
                () -> linkInfoService.updateLinkInfo(req)
        );
        assertTrue(ex.getMessage().contains(req.id()));
    }

    @Test
    void when_deleteExpiredLinks_expectRepositoryCall() {
        LinkShortenerProperty.Scheduler scheduler = mock(LinkShortenerProperty.Scheduler.class);
        LinkShortenerProperty.DeleteExpiredLinksJob job = mock(LinkShortenerProperty.DeleteExpiredLinksJob.class);

        when(linkShortenerProperty.scheduler()).thenReturn(scheduler);
        when(scheduler.deleteExpiredLinksJob()).thenReturn(job);

        when(job.expirationDays()).thenReturn(3);

        linkInfoService.deleteExpiredLinks();

        verify(linkInfoRepository).deleteExpiredLinks(argThat(dt ->
                !dt.isAfter(LocalDateTime.now().minusDays(3))
        ));
    }
}
