package com.grahambartley.nightborn.village;

import com.grahambartley.nightborn.dismember.BodyPart;
import com.grahambartley.nightborn.dismember.Dismemberment;
import com.grahambartley.nightborn.dismember.Handedness;
import com.grahambartley.nightborn.dismember.SilverFit;
import com.grahambartley.nightborn.vampire.Vampires;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.village.VillagerProfession;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public final class ClericMending {

  static final String BEGUN = "nightborn.cleric.mending.begun";
  static final String DONE = "nightborn.cleric.mending.done";
  static final String BROKEN = "nightborn.cleric.mending.broken";
  static final String REFUSED = "nightborn.cleric.mending.refused";
  static final int PARTICLE_EVERY = 4;

  private static final List<MendingRite> RITES = new ArrayList<>();

  private ClericMending() {}

  static void register() {
    UseEntityCallback.EVENT.register(ClericMending::onUse);
    ServerTickEvents.END_SERVER_TICK.register(ClericMending::tick);
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> RITES.clear());
  }

  public static ActionResult onUse(
      final PlayerEntity player,
      final World world,
      final Hand hand,
      final Entity entity,
      @Nullable final EntityHitResult hit) {
    final ItemStack held = player.getStackInHand(hand);
    if (world.isClient
        || !(entity instanceof VillagerEntity cleric)
        || cleric.isBaby()
        || cleric.getVillagerData().getProfession() != VillagerProfession.CLERIC
        || !held.isOf(Items.GOLDEN_APPLE)) {
      return ActionResult.PASS;
    }
    if (Vampires.isVampire(player)) {
      player.sendMessage(Text.translatable(REFUSED), true);
      return ActionResult.FAIL;
    }
    if (RITES.stream().anyMatch(rite -> rite.player().equals(player.getUuid()))) {
      return ActionResult.SUCCESS;
    }
    final long now = world.getTime();
    final Optional<BodyPart> part =
        SilverFit.mends(Dismemberment.state(player), Handedness.natural(player), now, false);
    if (part.isEmpty()) {
      return ActionResult.PASS;
    }
    held.decrementUnlessCreative(1, player);
    RITES.add(
        new MendingRite(player.getUuid(), cleric.getUuid(), part.get(), now + MendingRite.TICKS));
    world.playSound(
        null, cleric.getBlockPos(), SoundEvents.ENTITY_VILLAGER_WORK_CLERIC, SoundCategory.NEUTRAL);
    player.sendMessage(Text.translatable(BEGUN), true);
    return ActionResult.SUCCESS;
  }

  private static void tick(final MinecraftServer server) {
    RITES.removeIf(rite -> advance(server, rite));
  }

  private static boolean advance(final MinecraftServer server, final MendingRite rite) {
    final ServerPlayerEntity player = server.getPlayerManager().getPlayer(rite.player());
    final ServerWorld world = player == null ? null : player.getServerWorld();
    final Entity cleric = world == null ? null : world.getEntity(rite.cleric());
    final boolean clericHere = cleric != null && cleric.isAlive();
    final MendingRite.Step step =
        rite.step(
            player != null && player.isAlive(),
            clericHere,
            clericHere ? cleric.distanceTo(player) : Double.MAX_VALUE,
            player != null && Dismemberment.missing(player, rite.part()),
            player != null && Vampires.isVampire(player),
            world == null ? 0L : world.getTime());
    return switch (step) {
      case DROP -> true;
      case PRAY -> {
        pray(world, player, cleric);
        yield false;
      }
      case MEND -> {
        Dismemberment.heal(player, rite.part());
        world.playSound(
            null, player.getBlockPos(), SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.PLAYERS);
        player.sendMessage(Text.translatable(DONE), true);
        yield true;
      }
      case BREAK -> {
        player.getInventory().offerOrDrop(new ItemStack(Items.GOLDEN_APPLE));
        player.sendMessage(Text.translatable(BROKEN), true);
        yield true;
      }
    };
  }

  private static void pray(
      final ServerWorld world, final ServerPlayerEntity player, final Entity cleric) {
    if (cleric instanceof VillagerEntity villager) {
      villager.getLookControl().lookAt(player);
      villager.getNavigation().stop();
    }
    if (world.getTime() % PARTICLE_EVERY == 0) {
      world.spawnParticles(
          ParticleTypes.ENCHANT,
          player.getX(),
          player.getBodyY(0.6),
          player.getZ(),
          6,
          0.4,
          0.5,
          0.4,
          0.6);
    }
  }
}
