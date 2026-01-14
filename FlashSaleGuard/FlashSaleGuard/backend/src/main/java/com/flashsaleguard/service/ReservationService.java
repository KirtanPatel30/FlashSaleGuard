package com.flashsaleguard.service;

import com.flashsaleguard.dto.ReserveRequest;
import com.flashsaleguard.dto.ReserveResponse;
import com.flashsaleguard.model.Product;
import com.flashsaleguard.model.Reservation;
import com.flashsaleguard.model.ReservationStatus;
import com.flashsaleguard.repository.ProductRepository;
import com.flashsaleguard.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReservationService {

  private static final Duration DEFAULT_TTL = Duration.ofMinutes(5);

  private final ProductRepository productRepo;
  private final ReservationRepository reservationRepo;
  private final InventoryService inventory;

  @Transactional
  public ReserveResponse reserve(ReserveRequest req) {
    Product p = productRepo.findById(req.getSkuId())
        .orElseThrow(() -> new NotFoundException("SKU not found: " + req.getSkuId()));

    // Ensure Redis has a stock key (seed should do this, but this is a safe fallback).
    if (inventory.getStock(p.getSkuId()) < 0) {
      inventory.setStock(p.getSkuId(), p.availableInDb());
    }

    long reserveResult = inventory.tryReserveStock(p.getSkuId(), req.getQty());
    if (reserveResult == -2) {
      // key missing (race or not seeded) -> set from DB and retry once
      inventory.setStock(p.getSkuId(), p.availableInDb());
      reserveResult = inventory.tryReserveStock(p.getSkuId(), req.getQty());
    }
    if (reserveResult < 0) {
      throw new OutOfStockException("Out of stock for sku=" + p.getSkuId());
    }

    Instant now = Instant.now();
    Instant expiresAt = now.plus(DEFAULT_TTL);

    UUID reservationId = UUID.randomUUID();
    Reservation r = Reservation.builder()
        .reservationId(reservationId)
        .userId(req.getUserId())
        .skuId(req.getSkuId())
        .qty(req.getQty())
        .status(ReservationStatus.ACTIVE)
        .createdAt(now)
        .expiresAt(expiresAt)
        .build();
    reservationRepo.save(r);

    // Put a simple marker in Redis with TTL (helps debugging and demos).
    inventory.putReservationTtl(reservationId.toString(),
        req.getSkuId() + ":" + req.getQty() + ":" + req.getUserId(),
        DEFAULT_TTL);

    return ReserveResponse.builder()
        .reservationId(reservationId)
        .skuId(req.getSkuId())
        .qty(req.getQty())
        .expiresAt(expiresAt)
        .build();
  }

  @Transactional
  public void cancel(UUID reservationId) {
    Reservation r = reservationRepo.findById(reservationId)
        .orElseThrow(() -> new NotFoundException("Reservation not found: " + reservationId));

    if (r.getStatus() != ReservationStatus.ACTIVE) {
      throw new BadStateException("Reservation is not ACTIVE. status=" + r.getStatus());
    }

    r.setStatus(ReservationStatus.CANCELLED);
    reservationRepo.save(r);

    inventory.incrementStock(r.getSkuId(), r.getQty());
    inventory.deleteReservationKey(reservationId.toString());
  }

  @Transactional
  public int expire(Reservation r) {
    if (r.getStatus() != ReservationStatus.ACTIVE) return 0;
    r.setStatus(ReservationStatus.EXPIRED);
    reservationRepo.save(r);

    inventory.incrementStock(r.getSkuId(), r.getQty());
    inventory.deleteReservationKey(r.getReservationId().toString());
    return 1;
  }
}
