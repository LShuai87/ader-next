package com.ader.erp.boot;

import java.util.Map;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.mybatis.spring.annotation.MapperScan;

@SpringBootApplication(scanBasePackages = "com.ader.erp")
@ConfigurationPropertiesScan(basePackages = "com.ader.erp")
@MapperScan("com.ader.erp.identity.infrastructure.repository")
public class AderApiApplication {

  public static void main(String[] args) {
    SpringApplication application = new SpringApplication(AderApiApplication.class);
    application.setDefaultProperties(Map.of("spring.profiles.default", "dev"));
    application.run(args);
  }
}
