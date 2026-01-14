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
@Table(name = "reservations", indexes = {
    @Index(name = "idx_res_status_expires", columnList = "status, expires_at")
})
public class Reservation {

  @Id
  @Column(name = "reservation_id", nullable = false, updatable = false)
  private UUID reservationId;

  @Column(name = "user_id", nullable = false)
  private String userId;

  @Column(name = "sku_id", nullable = false)
  private String skuId;

  @Column(nullable = false)
  private int qty;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private ReservationStatus status;

  @Column(name = "expires_at", nullable = false)
  private Instant expiresAt;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt;
}
