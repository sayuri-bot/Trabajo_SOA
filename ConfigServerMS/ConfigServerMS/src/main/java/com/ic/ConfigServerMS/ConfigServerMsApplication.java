package com.ic.ConfigServerMS;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@EnableConfigServer
public class ConfigServerMsApplication {

	public static void main(String[] args) {
		SpringApplication.run(ConfigServerMsApplication.class, args);
	}

}
