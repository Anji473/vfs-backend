package com.vfs.loan;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@org.springframework.cloud.openfeign.EnableFeignClients
@SpringBootApplication
public class LoanServiceApplication {
	public static void main(String[] a) {
		SpringApplication.run(LoanServiceApplication.class, a);
	}
}
