package com.flashsaleguard.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "orders", uniqueConstraints = {
    @UniqueConstraint(name = "uk_orders_reservation", columnNames = {"reservation_id"})
})
public class Order {

  @Id
  @Column(name = "order_id", nullable = false, updatable = false)
  private UUID orderId;

  @Column(name = "reservation_id", nullable = false)
  private UUID reservationId;

  @Column(name = "user_id", nullable = false)
  private String userId;

  @Column(name = "sku_id", nullable = false)
  private String skuId;

  @Column(nullable = false)
  private int qty;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private OrderStatus status;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt;
}
