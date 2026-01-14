package com.flashsaleguard.dto;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class ReserveResponse {
  private UUID reservationId;
  private String skuId;
  private int qty;
  private Instant expiresAt;
}
