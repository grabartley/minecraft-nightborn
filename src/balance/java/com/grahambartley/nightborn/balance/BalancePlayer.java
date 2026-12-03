package com.grahambartley.nightborn.balance;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.server.world.ServerWorld;

public final class BalancePlayer extends FakePlayer {

  private String kit = "bare hands";

  public BalancePlayer(final ServerWorld world, final String name) {
    super(world, new GameProfile(UUID.randomUUID(), name));
  }

  public String kit() {
    return kit;
  }

  public void setKit(final String kit) {
    this.kit = kit;
  }
}
