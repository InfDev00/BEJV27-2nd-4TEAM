package com.example.backend.model.repository;

import com.example.backend.model.entity.MemberRestriction;
import com.example.backend.model.enums.RestrictionType;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface MemberRestrictionRepository extends JpaRepository<MemberRestriction, Long> {

    @Query("""
            select m from MemberRestriction m
            where m.member.id = :memberId and m.restrictionType = :type
              and m.startAt <= :now and m.endAt > :now
            order by m.endAt desc limit 1
            """)
    public Optional<MemberRestriction> findFinalRestriction(@Param("now") LocalDateTime now,
                                                            @Param("memberId") Long memberId,
                                                            @Param("type") RestrictionType type);

    @Query("select r from MemberRestriction r join fetch r.member order by r.id desc")
    Slice<MemberRestriction> findAllWithMember(Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<MemberRestriction> findWithLockById(Long id);

    @Query("select count(*) from MemberRestriction m where m.member.id = :memberId and m.restrictionType = :restrictionType")
    Integer countRestrictionByMemberId(@Param(value = "memberId") Long memberId,@Param(value = "restrictionType") RestrictionType restrictionType);
}
