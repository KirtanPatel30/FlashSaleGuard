package com.flashsaleguard.service;

public class BadStateException extends RuntimeException {
  public BadStateException(String message) { super(message); }
}
