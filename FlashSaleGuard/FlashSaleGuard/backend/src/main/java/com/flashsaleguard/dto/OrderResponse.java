package com.flashsaleguard.dto;

import com.flashsaleguard.model.OrderStatus;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class OrderResponse {
  private UUID orderId;
  private UUID reservationId;
  private String skuId;
  private int qty;
  private OrderStatus status;
  private Instant createdAt;
}
