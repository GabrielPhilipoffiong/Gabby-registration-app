package com.devops.registration;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/**
 * Entry point for both:
 *  - Embedded run (mvn spring-boot:run / java -jar)
 *  - WAR deployment on external Tomcat 10+
 *
 * Extending SpringBootServletInitializer is what makes the WAR
 * bootable by an external servlet container.
 */
@SpringBootApplication
public class RegistrationApplication extends SpringBootServletInitializer {

    /**
     * Required override so Tomcat's servlet container can bootstrap
     * the Spring context without a main() call.
     */
    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder builder) {
        return builder.sources(RegistrationApplication.class);
    }

    public static void main(String[] args) {
        SpringApplication.run(RegistrationApplication.class, args);
    }
}
