package com.print_hello_world.lingrow_backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class LingrowBackendApplication {
	public static void main(String[] args) {
		try {
			SpringApplication.run(LingrowBackendApplication.class, args);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

}
