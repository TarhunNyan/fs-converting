package org.sg01.example.fc.fcs;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableKafka
@EnableScheduling
@SpringBootApplication
public class FileConvertingApplication {

    public static void main(String[] args) {
        SpringApplication.run(FileConvertingApplication.class, args);
    }

}
