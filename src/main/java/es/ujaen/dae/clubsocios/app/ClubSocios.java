package es.ujaen.dae.clubsocios.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = {
		"es.ujaen.dae.clubsocios.servicios",
		"es.ujaen.dae.clubsocios.repositorios",
		"es.ujaen.dae.clubsocios.rest",
		"es.ujaen.dae.clubsocios.seguridad"
})
@EntityScan(basePackages = "es.ujaen.dae.clubsocios.entidades")
@EnableScheduling
public class ClubSocios {
	public static void main(String[] args) {
		SpringApplication.run(ClubSocios.class, args);
	}

}
