package com.ader.erp.boot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication(scanBasePackages = "com.ader.erp")
@ConfigurationPropertiesScan(basePackages = "com.ader.erp")
public class AderApiApplication {

  public static void main(String[] args) {
    SpringApplication.run(AderApiApplication.class, args);
  }
}
