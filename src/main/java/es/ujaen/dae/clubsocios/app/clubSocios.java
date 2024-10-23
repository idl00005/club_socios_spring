package es.ujaen.dae.clubsocios.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;

import javax.sql.DataSource;

@SpringBootApplication(scanBasePackages = "es.ujaen.dae.clubsocios.servicios")
@EnableScheduling
public class clubSocios {
	public static void main(String[] args) {
		SpringApplication.run(clubSocios.class, args);
	}

}
