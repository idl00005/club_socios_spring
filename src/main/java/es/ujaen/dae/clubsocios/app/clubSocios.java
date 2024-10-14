package es.ujaen.dae.clubsocios.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "es.ujaen.dae.clubsocios.servicios")
public class clubSocios {

	public static void main(String[] args) {
		SpringApplication.run(clubSocios.class, args);
	}

}
