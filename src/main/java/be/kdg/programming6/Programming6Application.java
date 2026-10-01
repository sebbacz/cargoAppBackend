package be.kdg.programming6;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class Programming6Application {

	private static final Logger logger = LoggerFactory.getLogger(Programming6Application.class);


	public static void main(String[] args) {
		ApplicationModules modules = ApplicationModules.of(Programming6Application.class);
		modules.forEach(module -> logger.info("Module: " + module.getIdentifier()));

		SpringApplication.run(Programming6Application.class, args);
	}

}
