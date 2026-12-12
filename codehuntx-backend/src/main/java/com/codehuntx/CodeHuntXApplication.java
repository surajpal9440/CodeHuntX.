package com.codehuntx;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

@SpringBootApplication
@EnableMongoAuditing
public class CodeHuntXApplication {

    public static void main(String[] args) {
        SpringApplication.run(CodeHuntXApplication.class, args);
    }
}
