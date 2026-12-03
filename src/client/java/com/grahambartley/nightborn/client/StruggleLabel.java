package com.grahambartley.nightborn.client;

import java.util.Optional;

public enum StruggleLabel {
  PROMPT("nightborn.feeding.struggle_prompt", true),
  HELD("nightborn.feeding.held", false),
  VICTIM_STRUGGLES("nightborn.feeding.victim_struggles", true);

  private final String key;
  private final boolean bar;

  StruggleLabel(final String key, final boolean bar) {
    this.key = key;
    this.bar = bar;
  }

  public static Optional<StruggleLabel> of(
      final Optional<Boolean> ownGripStruggles, final Optional<Boolean> victimStruggles) {
    if (ownGripStruggles.isPresent()) {
      return Optional.of(ownGripStruggles.get() ? PROMPT : HELD);
    }
    return victimStruggles.filter(Boolean::booleanValue).map(struggles -> VICTIM_STRUGGLES);
  }

  public String key() {
    return key;
  }

  public boolean bar() {
    return bar;
  }
}
