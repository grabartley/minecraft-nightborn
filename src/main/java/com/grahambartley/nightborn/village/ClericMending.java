package com.grahambartley.nightborn.village;

import com.grahambartley.nightborn.dismember.BodyPart;
import com.grahambartley.nightborn.dismember.Dismemberment;
import com.grahambartley.nightborn.dismember.Handedness;
import com.grahambartley.nightborn.dismember.LimbMoments;
import com.grahambartley.nightborn.dismember.SilverFit;
import com.grahambartley.nightborn.dismember.StillHold;
import com.grahambartley.nightborn.skill.ClipShow;
import com.grahambartley.nightborn.speech.Speech;
import com.grahambartley.nightborn.vampire.Vampires;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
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
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.village.VillagerProfession;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public final class ClericMending {

  static final Identifier BEGUN = Speech.lines("cleric/begun");
  static final Identifier DONE = Speech.lines("cleric/done");
  static final String BROKEN = "nightborn.cleric.mending.broken";
  static final Identifier REFUSED = Speech.lines("cleric/refused");
  static final Identifier SILVER_FIRST = Speech.lines("cleric/silver_first");
  static final Identifier NO_APPLE = Speech.lines("cleric/no_apple");
  static final int PARTICLE_EVERY = 4;

  private static final List<MendingRite> RITES = new ArrayList<>();
  private static final Map<UUID, StillHold> KNEELING = new HashMap<>();

  private ClericMending() {}

  static void register() {
    UseEntityCallback.EVENT.register(ClericMending::onUse);
    ServerTickEvents.END_SERVER_TICK.register(ClericMending::tick);
    ServerLifecycleEvents.SERVER_STOPPED.register(
        server -> {
          RITES.clear();
          KNEELING.clear();
        });
  }

  public static ActionResult onUse(
      final PlayerEntity player,
      final World world,
      final Hand hand,
      final Entity entity,
      @Nullable final EntityHitResult hit) {
    if (world.isClient || !(entity instanceof VillagerEntity cleric)) {
      return ActionResult.PASS;
    }
    final long now = world.getTime();
    final Optional<BodyPart> part =
        SilverFit.mends(Dismemberment.state(player), Handedness.natural(player), now);
    return switch (MendingRite.offer(
        !cleric.isBaby() && cleric.getVillagerData().getProfession() == VillagerProfession.CLERIC,
        player.getStackInHand(hand).isOf(Items.GOLDEN_APPLE),
        Vampires.isVampire(player),
        LimbMoments.busy(player)
            || RITES.stream().anyMatch(rite -> rite.player().equals(player.getUuid())),
        part.isPresent(),
        !Dismemberment.state(player).replacedParts().isEmpty())) {
      case PASS -> ActionResult.PASS;
      case BUSY -> ActionResult.SUCCESS;
      case SILVER_FIRST -> {
        Speech.sayOneOf(player, cleric, SILVER_FIRST);
        yield ActionResult.SUCCESS;
      }
      case REFUSE -> {
        Speech.sayOneOf(player, cleric, REFUSED);
        yield ActionResult.FAIL;
      }
      case BEGIN -> {
        RITES.add(
            new MendingRite(
                player.getUuid(), cleric.getUuid(), part.orElseThrow(), now + MendingRite.TICKS));
        world.playSound(
            null,
            cleric.getBlockPos(),
            SoundEvents.ENTITY_VILLAGER_WORK_CLERIC,
            SoundCategory.NEUTRAL);
        Speech.sayOneOf(player, cleric, BEGUN);
        if (player instanceof ServerPlayerEntity kneeler) {
          KNEELING.put(kneeler.getUuid(), new StillHold(kneeler.getPos(), kneeler.hurtTime));
          ClipShow.show(kneeler, MendingRite.KNEEL);
        }
        yield ActionResult.SUCCESS;
      }
    };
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
            player != null
                && (player.isInCreativeMode()
                    || player.getInventory().count(Items.GOLDEN_APPLE) > 0),
            world == null ? 0L : world.getTime());
    return switch (step) {
      case DROP -> {
        KNEELING.remove(rite.player());
        yield true;
      }
      case PRAY -> {
        final StillHold hold = KNEELING.get(rite.player());
        if (hold != null && LimbMoments.busy(player)) {
          KNEELING.remove(rite.player());
        } else if (hold != null && hold.breaksOn(player.getPos(), player.hurtTime)) {
          stand(player);
        }
        pray(world, player, cleric);
        yield false;
      }
      case MEND -> {
        if (KNEELING.remove(rite.player()) != null) {
          ClipShow.show(player, MendingRite.RISE);
        }
        if (!player.isInCreativeMode()) {
          player
              .getInventory()
              .remove(
                  stack -> stack.isOf(Items.GOLDEN_APPLE),
                  1,
                  player.playerScreenHandler.getCraftingInput());
        }
        Dismemberment.heal(player, rite.part());
        world.playSound(
            null, player.getBlockPos(), SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.PLAYERS);
        Speech.sayOneOf(player, cleric, DONE);
        yield true;
      }
      case NO_APPLE -> {
        stand(player);
        Speech.sayOneOf(player, cleric, NO_APPLE);
        yield true;
      }
      case BREAK -> {
        stand(player);
        player.sendMessage(Text.translatable(BROKEN), false);
        yield true;
      }
    };
  }

  private static void stand(final ServerPlayerEntity player) {
    if (KNEELING.remove(player.getUuid()) != null) {
      ClipShow.stop(player);
    }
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
