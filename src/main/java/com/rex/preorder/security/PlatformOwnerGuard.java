package com.rex.preorder.security;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

@Component
public class PlatformOwnerGuard {
  private final Set<String> subjects;

  public PlatformOwnerGuard(@Value("${app.owner.subjects:}") String subjectsCsv) {
    if (subjectsCsv == null || subjectsCsv.isBlank()) {
      this.subjects = Set.of();
    } else {
      this.subjects = Arrays.stream(subjectsCsv.split("\\s*,\\s*"))
          .filter(value -> !value.isBlank())
          .collect(Collectors.toUnmodifiableSet());
    }
  }

  public void requireOwner(Authentication authentication) {
    if (!(authentication instanceof JwtAuthenticationToken jwtAuth)) {
      throw new AccessDeniedException("Owner access required");
    }
    String sub = jwtAuth.getToken().getSubject();
    if (!subjects.contains(sub)) {
      throw new AccessDeniedException("Owner access required");
    }
  }
}
