package com.grahambartley.nightborn.guild;

import java.util.Optional;
import net.minecraft.util.math.BlockPos;

public final class HunterRefuge {

  private HunterRefuge() {}

  public static Optional<BlockPos> pick(
      final boolean raiding,
      final boolean inParty,
      final Optional<BlockPos> leader,
      final Optional<BlockPos> camp) {
    if (raiding) {
      return Optional.empty();
    }
    return inParty ? leader : camp;
  }
}
