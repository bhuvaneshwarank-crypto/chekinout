package com.checkinout.CheckInOut;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CheckInOutApplication {

	public static void main(String[] args) {
		SpringApplication.run(CheckInOutApplication.class, args);
	}

}
