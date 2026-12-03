package com.grahambartley.nightborn.balance;

import com.grahambartley.nightborn.guild.HunterKit;
import com.mojang.authlib.GameProfile;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.server.world.ServerWorld;

public final class BalancePlayer extends FakePlayer {

  private String kit = "bare hands";
  private HunterKit carried;

  public BalancePlayer(final ServerWorld world, final String name) {
    super(world, new GameProfile(UUID.randomUUID(), name));
  }

  public String kit() {
    return kit;
  }

  public void setKit(final String kit) {
    this.kit = kit;
  }

  public Optional<HunterKit> carried() {
    return Optional.ofNullable(carried);
  }

  public void carry(final HunterKit carried) {
    this.carried = carried;
  }
}
