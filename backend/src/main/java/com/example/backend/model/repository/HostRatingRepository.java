package com.example.backend.model.repository;

import com.example.backend.model.dto.host.HostRatingSummaryDto;
import com.example.backend.model.entity.HostRating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface HostRatingRepository extends JpaRepository<HostRating, Long> {

    @Query("""
        SELECT COALESCE(AVG(r.score), 0.0), COUNT(r)
        FROM HostRating r
        WHERE r.ratee.id = :rateeId
        """)
    HostRatingSummaryDto findSummaryByRateeId(Long rateeId);

    boolean existsByPost_IdAndRater_Id(Long post_id, Long rater_id);
}
