package com.flashsaleguard.controller;

import com.flashsaleguard.dto.ReserveRequest;
import com.flashsaleguard.dto.ReserveResponse;
import com.flashsaleguard.service.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/reservations")
public class ReservationController {

  private final ReservationService reservationService;

  @PostMapping
  public ReserveResponse reserve(@Valid @RequestBody ReserveRequest req) {
    return reservationService.reserve(req);
  }

  @PostMapping("/{id}/cancel")
  public void cancel(@PathVariable("id") UUID reservationId) {
    reservationService.cancel(reservationId);
  }
}
