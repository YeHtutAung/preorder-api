package com.rex.preorder.service;

import java.security.SecureRandom;
import org.springframework.stereotype.Component;

@Component
public class OrderCodeGenerator {
  private static final char[] ALPHABET =
      "0123456789ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz".toCharArray();
  private static final int RANDOM_LENGTH = 10;
  private final SecureRandom random = new SecureRandom();

  public String generateWithPrefix(String prefix) {
    String normalized = normalizePrefix(prefix);
    return normalized + "-" + randomString();
  }

  private String randomString() {
    char[] out = new char[RANDOM_LENGTH];
    for (int i = 0; i < RANDOM_LENGTH; i++) {
      out[i] = ALPHABET[random.nextInt(ALPHABET.length)];
    }
    return new String(out);
  }

  private String normalizePrefix(String prefix) {
    if (prefix == null || prefix.isBlank()) {
      return "PO";
    }
    String lettersOnly = prefix.replaceAll("[^A-Za-z]", "");
    if (lettersOnly.length() >= 2) {
      return lettersOnly.substring(0, 2).toUpperCase();
    }
    if (lettersOnly.length() == 1) {
      return (lettersOnly + "O").toUpperCase();
    }
    return "PO";
  }
}
