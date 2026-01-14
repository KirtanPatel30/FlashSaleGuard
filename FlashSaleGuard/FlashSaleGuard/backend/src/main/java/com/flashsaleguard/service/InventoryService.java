package com.flashsaleguard.service;

import com.flashsaleguard.util.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class InventoryService {

  private final StringRedisTemplate redis;
  private final DefaultRedisScript<Long> reserveStockScript;

  public long getStock(String skuId) {
    String v = redis.opsForValue().get(Keys.stockKey(skuId));
    if (v == null) return -1;
    try { return Long.parseLong(v); } catch (NumberFormatException e) { return -1; }
  }

  public void setStock(String skuId, long value) {
    redis.opsForValue().set(Keys.stockKey(skuId), Long.toString(Math.max(value, 0)));
  }

  public void incrementStock(String skuId, long delta) {
    redis.opsForValue().increment(Keys.stockKey(skuId), delta);
  }

  /**
   * Attempts to reserve stock using a single atomic Lua script.
   * Returns:
   *  -1 = not enough stock
   *  -2 = stock key missing
   *  >=0 = new stock value after decrement
   */
  public long tryReserveStock(String skuId, int qty) {
    return redis.execute(reserveStockScript, java.util.List.of(Keys.stockKey(skuId)), Integer.toString(qty));
  }

  public void putReservationTtl(String reservationId, String value, Duration ttl) {
    redis.opsForValue().set(Keys.reservationKey(reservationId), value, ttl);
  }

  public void deleteReservationKey(String reservationId) {
    redis.delete(Keys.reservationKey(reservationId));
  }

  public String getIdempotency(String key) {
    return redis.opsForValue().get(Keys.idempotencyKey(key));
  }

  public void setIdempotency(String key, String orderId, Duration ttl) {
    redis.opsForValue().set(Keys.idempotencyKey(key), orderId, ttl);
  }
}
