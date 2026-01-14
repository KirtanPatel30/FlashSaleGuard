package com.flashsaleguard.repository;

import com.flashsaleguard.model.Reservation;
import com.flashsaleguard.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface ReservationRepository extends JpaRepository<Reservation, UUID> {
  List<Reservation> findByStatusAndExpiresAtBefore(ReservationStatus status, Instant time);
}
