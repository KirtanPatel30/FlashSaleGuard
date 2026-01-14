package com.flashsaleguard.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SeedProductRequest {
  @NotBlank
  private String skuId;

  @NotBlank
  private String name;

  @Min(0)
  private long totalStock;

  @Min(0)
  private long soldStock;
}
