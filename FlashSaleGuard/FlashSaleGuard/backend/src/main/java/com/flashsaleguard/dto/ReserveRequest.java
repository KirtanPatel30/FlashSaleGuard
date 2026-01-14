package com.flashsaleguard.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ReserveRequest {
  @NotBlank
  private String userId;

  @NotBlank
  private String skuId;

  @Min(1)
  private int qty;
}
