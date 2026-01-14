package com.flashsaleguard.util;

public final class Keys {
  private Keys() {}

  public static String stockKey(String skuId) {
    return "stock:" + skuId;
  }

  public static String reservationKey(String reservationId) {
    return "res:" + reservationId;
  }

  public static String idempotencyKey(String key) {
    return "idemp:" + key;
  }
}
