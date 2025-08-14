package com.igor.linkshortener.repository;

import com.igor.linkshortener.model.LinkInfo;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LinkInfoRepository extends JpaRepository<LinkInfo, UUID> {

    @Query("""
            FROM LinkInfo
            WHERE shortLink = :shortLink
            AND active = TRUE
            AND (endTime IS NULL OR endTime > :endTime)
            """)
    Optional<LinkInfo> findActiveShortLink(String shortLink, LocalDateTime endTime);

    @Query("""
            UPDATE LinkInfo
            SET openingCount = openingCount + 1
            WHERE shortLink = :shortLink
            """)
    @Modifying
    @Transactional
    void incrementOpeningCountByShortLink(String shortLink);

    @Query(""" 
            FROM LinkInfo
            WHERE (:linkPart IS NULL OR lower(link) LIKE '%' || lower(cast(:linkPart AS String)) || '%')
              AND (cast(:endTimeFrom AS DATE) IS NULL OR endTime >= :endTimeFrom)
              AND (cast(:endTimeTo AS DATE) IS NULL OR endTime <= :endTimeTo)
              AND (:descriptionPart IS NULL OR lower(description) LIKE '%' || lower(cast(:descriptionPart AS String)) || '%')
              AND (:active IS NULL OR active = :active)
            """)
    List<LinkInfo> findByFilter(String linkPart,
                                LocalDateTime endTimeFrom,
                                LocalDateTime endTimeTo,
                                String descriptionPart,
                                Boolean active,
                                Pageable pageable);

    @Modifying
    @Transactional
    @Query("""
            DELETE FROM LinkInfo l 
            WHERE l.active = FALSE 
            AND l.lastUpdateTime < :cutoffDate
            """)
    int deleteExpiredLinks(LocalDateTime cutoffDate);

}
