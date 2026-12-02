package com.pointwest.topaz.fundtrackerapi.repository;

import com.pointwest.topaz.fundtrackerapi.model.ViolationRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ViolationRecordRepository extends JpaRepository<ViolationRecord, Long> {
    List<ViolationRecord> findByDateLoggedBetween(LocalDateTime start, LocalDateTime end);

    @Query("""
            select new com.pointwest.topaz.fundtrackerapi.dto.ViolationSummaryRow(
                v.violator.id, v.violator.name, v.violator.pod, v.violationType.description,
                count(v.id), coalesce(sum(coalesce(v.amountAssessed, v.violationType.defaultAmount)), 0.0)
            )
            from ViolationRecord v
            where v.dateLogged >= :start and v.dateLogged < :end
            group by v.violator.id, v.violator.name, v.violator.pod, v.violationType.description
            order by v.violator.name, v.violationType.description
            """)
    List<com.pointwest.topaz.fundtrackerapi.dto.ViolationSummaryRow> summarizeByMemberAndType(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);
}
