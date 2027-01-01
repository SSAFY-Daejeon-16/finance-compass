package kr.fincompass.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "kr.fincompass")
public class FcApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(FcApiApplication.class, args);
    }
}
