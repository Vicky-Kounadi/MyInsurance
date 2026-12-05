package com.example.my_insurance;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.jms.annotation.EnableJms;

//for jms to enable lsiteners/consumers
@EnableJms
@SpringBootApplication
public class MyInsuranceApplication {

	public static void main(String[] args) {
		SpringApplication.run(MyInsuranceApplication.class, args);
	}

}
