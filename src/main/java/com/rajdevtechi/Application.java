package com.rajdevtechi;


import com.rajdevtechi.service.S3CsvToDynamoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

@SpringBootApplication
@EnableScheduling   // 🔹 Enables Spring's scheduling support
public class Application {
    @Autowired
    private S3CsvToDynamoService ingestionService;
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    /**
     * Runs every 5 minutes on the clock (e.g. 00,05,10… minutes).
     * Adjust cron or fixedRate as needed.
     */
    @Scheduled(cron = "0 */1 * * * *")
    public void scheduledTask() throws Exception {
        System.out.println("Scheduler triggered at 1: " + java.time.LocalDateTime.now());

        int rows = ingestionService.ingestOnce();

        System.out.println("Scheduler triggered at 2: " + java.time.LocalDateTime.now());
        // TODO: place your S3→Dynamo ingestion call here
    }
}

