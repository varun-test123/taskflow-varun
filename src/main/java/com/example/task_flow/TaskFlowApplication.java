package com.example.task_flow;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
@Slf4j
public class TaskFlowApplication {

	public static void main(String[] args) {
		ConfigurableApplicationContext context = SpringApplication.run(TaskFlowApplication.class, args);

		Runtime.getRuntime().addShutdownHook(new Thread(() -> {
			log.info("Received shutdown signal, gracefully shutting down...");
			context.close();
			log.info("Application shut down successfully.");
		}));
	}

}
