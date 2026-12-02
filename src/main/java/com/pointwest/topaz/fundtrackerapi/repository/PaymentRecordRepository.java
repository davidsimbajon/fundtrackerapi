package com.pointwest.topaz.fundtrackerapi.repository;

import com.pointwest.topaz.fundtrackerapi.model.PaymentRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PaymentRecordRepository extends JpaRepository<PaymentRecord, Long> {
    List<PaymentRecord> findByPaymentDateBetween(LocalDateTime start, LocalDateTime end);

    @Query("""
            select new com.pointwest.topaz.fundtrackerapi.dto.PaymentSummaryRow(
                p.teamMember.id, p.teamMember.name, p.teamMember.pod, p.modeOfPayment,
                count(p.id), coalesce(sum(p.amountPaid), 0.0)
            )
            from PaymentRecord p
            where p.paymentDate >= :start and p.paymentDate < :end
            group by p.teamMember.id, p.teamMember.name, p.teamMember.pod, p.modeOfPayment
            order by p.teamMember.name, p.modeOfPayment
            """)
    List<com.pointwest.topaz.fundtrackerapi.dto.PaymentSummaryRow> summarizeByMemberAndMode(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);
}
