package com.pointwest.topaz.fundtrackerapi;

import com.pointwest.topaz.fundtrackerapi.repository.PaymentRecordRepository;
import com.pointwest.topaz.fundtrackerapi.repository.ViolationRecordRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;

@SpringBootTest
class FundtrackerapiApplicationTests {

	@Autowired
	private ViolationRecordRepository violationRecordRepository;

	@Autowired
	private PaymentRecordRepository paymentRecordRepository;

	@Test
	void contextLoads() {
	}

	@Test
	void weeklyAggregationQueriesExecute() {
		LocalDateTime end = LocalDateTime.now();
		LocalDateTime start = end.minusDays(7);

		Assertions.assertNotNull(violationRecordRepository.summarizeByMemberAndType(start, end));
		Assertions.assertNotNull(paymentRecordRepository.summarizeByMemberAndMode(start, end));
	}
}
