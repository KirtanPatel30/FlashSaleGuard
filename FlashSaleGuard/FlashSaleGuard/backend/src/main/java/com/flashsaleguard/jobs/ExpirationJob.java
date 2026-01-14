package com.flashsaleguard.jobs;

import com.flashsaleguard.model.Reservation;
import com.flashsaleguard.model.ReservationStatus;
import com.flashsaleguard.repository.ReservationRepository;
import com.flashsaleguard.service.ReservationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ExpirationJob {

  private final ReservationRepository reservationRepo;
  private final ReservationService reservationService;

  @Scheduled(fixedDelay = 60_000) // every 60 seconds
  public void expireOldReservations() {
    Instant now = Instant.now();
    List<Reservation> expired = reservationRepo.findByStatusAndExpiresAtBefore(ReservationStatus.ACTIVE, now);
    if (expired.isEmpty()) return;

    int count = 0;
    for (Reservation r : expired) {
      try {
        count += reservationService.expire(r);
      } catch (Exception e) {
        log.warn("Failed to expire reservation {}: {}", r.getReservationId(), e.getMessage());
      }
    }
    log.info("Expired {} reservations", count);
  }
}
