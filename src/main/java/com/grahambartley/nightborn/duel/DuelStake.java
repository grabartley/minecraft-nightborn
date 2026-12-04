package com.grahambartley.nightborn.duel;

import java.util.UUID;
import net.minecraft.server.MinecraftServer;

public interface DuelStake {

  boolean open(MinecraftServer server);

  void settle(MinecraftServer server, Duel duel, UUID loser);
}
