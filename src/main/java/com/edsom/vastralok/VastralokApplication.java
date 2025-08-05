package com.edsom.vastralok;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = "com.edsom.vastralok")
@EnableScheduling
public class VastralokApplication {

	public static void main(String[] args) {
		SpringApplication.run(VastralokApplication.class, args);
	}

}
