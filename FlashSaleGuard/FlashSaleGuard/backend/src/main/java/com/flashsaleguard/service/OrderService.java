package com.flashsaleguard.service;

import com.flashsaleguard.dto.OrderResponse;
import com.flashsaleguard.model.*;
import com.flashsaleguard.repository.OrderRepository;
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
public class OrderService {

  private final ReservationRepository reservationRepo;
  private final OrderRepository orderRepo;
  private final ProductRepository productRepo;
  private final InventoryService inventory;

  @Transactional
  public OrderResponse confirm(UUID reservationId, String idempotencyKey) {
    if (idempotencyKey == null || idempotencyKey.isBlank()) {
      throw new BadStateException("Missing Idempotency-Key header.");
    }

    // If we already processed this key, return the same order
    String cachedOrderId = inventory.getIdempotency(idempotencyKey);
    if (cachedOrderId != null) {
      UUID oid = UUID.fromString(cachedOrderId);
      Order o = orderRepo.findById(oid)
          .orElseThrow(() -> new NotFoundException("Order missing for idempotency key."));
      return toResponse(o);
    }

    Reservation r = reservationRepo.findById(reservationId)
        .orElseThrow(() -> new NotFoundException("Reservation not found: " + reservationId));

    if (r.getStatus() != ReservationStatus.ACTIVE) {
      // If already confirmed, return existing order by reservationId (if present)
      if (r.getStatus() == ReservationStatus.CONFIRMED) {
        Order existing = orderRepo.findByReservationId(reservationId)
            .orElseThrow(() -> new NotFoundException("Order not found for confirmed reservation."));
        inventory.setIdempotency(idempotencyKey, existing.getOrderId().toString(), Duration.ofHours(24));
        return toResponse(existing);
      }
      throw new BadStateException("Reservation not ACTIVE. status=" + r.getStatus());
    }

    if (r.getExpiresAt().isBefore(Instant.now())) {
      // Treat as expired (job will also clean up)
      r.setStatus(ReservationStatus.EXPIRED);
      reservationRepo.save(r);
      inventory.incrementStock(r.getSkuId(), r.getQty());
      throw new BadStateException("Reservation expired.");
    }

    // Simulate payment success (you can later plug in a payment service)
    boolean paymentOk = true;
    if (!paymentOk) {
      throw new BadStateException("Payment failed.");
    }

    // Confirm reservation
    r.setStatus(ReservationStatus.CONFIRMED);
    reservationRepo.save(r);

    // Update product sold stock
    Product p = productRepo.findById(r.getSkuId())
        .orElseThrow(() -> new NotFoundException("SKU not found: " + r.getSkuId()));
    p.setSoldStock(p.getSoldStock() + r.getQty());
    productRepo.save(p);

    Order o = Order.builder()
        .orderId(UUID.randomUUID())
        .reservationId(r.getReservationId())
        .userId(r.getUserId())
        .skuId(r.getSkuId())
        .qty(r.getQty())
        .status(OrderStatus.PAID)
        .createdAt(Instant.now())
        .build();
    orderRepo.save(o);

    // Store idempotency mapping (24h)
    inventory.setIdempotency(idempotencyKey, o.getOrderId().toString(), Duration.ofHours(24));
    // Optional: clear reservation TTL marker
    inventory.deleteReservationKey(reservationId.toString());

    return toResponse(o);
  }

  private OrderResponse toResponse(Order o) {
    return OrderResponse.builder()
        .orderId(o.getOrderId())
        .reservationId(o.getReservationId())
        .skuId(o.getSkuId())
        .qty(o.getQty())
        .status(o.getStatus())
        .createdAt(o.getCreatedAt())
        .build();
  }
}
