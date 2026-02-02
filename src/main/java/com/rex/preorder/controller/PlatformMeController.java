package com.rex.preorder.controller;

import com.rex.preorder.security.PlatformOwnerGuard;
import java.util.Map;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/platform/me")
public class PlatformMeController {
  private final PlatformOwnerGuard platformOwnerGuard;

  public PlatformMeController(PlatformOwnerGuard platformOwnerGuard) {
    this.platformOwnerGuard = platformOwnerGuard;
  }

  @GetMapping
  public Map<String, Boolean> get(Authentication authentication) {
    platformOwnerGuard.requireOwner(authentication);
    return Map.of("isOwner", true);
  }
}
