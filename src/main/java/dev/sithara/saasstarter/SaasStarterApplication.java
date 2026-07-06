package dev.sithara.saasstarter;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class SaasStarterApplication {

    public static void main(String[] args) {
        SpringApplication.run(SaasStarterApplication.class, args);
    }
}
