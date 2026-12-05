package com.grahambartley.nightborn.trick;

import java.util.UUID;

public record Landed(long at, UUID victim, boolean spent) {

  public Landed spend() {
    return new Landed(at, victim, true);
  }

  public Landed givenBack(final Landed claimed) {
    return equals(claimed.spend()) ? claimed : this;
  }
}
