package com.flashsaleguard;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class FlashSaleGuardApplication {
  public static void main(String[] args) {
    SpringApplication.run(FlashSaleGuardApplication.class, args);
  }
}
