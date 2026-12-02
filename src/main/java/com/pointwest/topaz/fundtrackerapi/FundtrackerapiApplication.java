package com.pointwest.topaz.fundtrackerapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class FundtrackerapiApplication {

	public static void main(String[] args) {
		SpringApplication.run(FundtrackerapiApplication.class, args);
	}

}
