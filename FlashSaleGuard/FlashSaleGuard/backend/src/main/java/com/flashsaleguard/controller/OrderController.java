package com.flashsaleguard.controller;

import com.flashsaleguard.dto.ConfirmOrderRequest;
import com.flashsaleguard.dto.OrderResponse;
import com.flashsaleguard.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/orders")
public class OrderController {

  private final OrderService orderService;

  @PostMapping("/confirm")
  public OrderResponse confirm(@RequestHeader("Idempotency-Key") String idempotencyKey,
                               @Valid @RequestBody ConfirmOrderRequest req) {
    return orderService.confirm(req.getReservationId(), idempotencyKey);
  }
}
