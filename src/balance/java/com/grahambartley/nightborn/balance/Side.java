package com.grahambartley.nightborn.balance;

import java.util.Locale;

public enum Side {
  VAMPIRES,
  HUNTERS;

  public Side other() {
    return this == VAMPIRES ? HUNTERS : VAMPIRES;
  }

  public String label() {
    return name().toLowerCase(Locale.ROOT);
  }
}
