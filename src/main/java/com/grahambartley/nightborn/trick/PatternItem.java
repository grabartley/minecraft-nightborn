package com.grahambartley.nightborn.trick;

import net.minecraft.item.Item;

public class PatternItem extends Item {

  private final int seal;

  public PatternItem(final int seal, final Settings settings) {
    super(settings);
    this.seal = seal;
  }

  public int seal() {
    return seal;
  }
}
