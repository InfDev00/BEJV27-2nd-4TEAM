package com.example.backend.model.repository;

import com.example.backend.model.entity.MemberRestriction;
import com.example.backend.model.enums.RestrictionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface MemberRestrictionRepository extends JpaRepository<MemberRestriction, Long> {

    @Query("select m from MemberRestriction m where m.endAt > :now and m.member.id = :memberId and m.restrictionType = :type order by m.endAt desc limit 1")
    public Optional<MemberRestriction> findFinalRestriction(@Param("now") LocalDateTime now,
                                                            @Param("memberId") Long memberId,
                                                            @Param("type") RestrictionType type);
}
