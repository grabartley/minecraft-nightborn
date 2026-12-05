package com.grahambartley.nightborn.balance;

import com.grahambartley.nightborn.age.AgeLadder;
import com.grahambartley.nightborn.age.StageRanks;
import com.grahambartley.nightborn.downed.Downed;
import com.grahambartley.nightborn.fight.WindUps;
import com.grahambartley.nightborn.gear.HandCrossbowItem;
import com.grahambartley.nightborn.gun.GunItem;
import com.grahambartley.nightborn.gun.Reloader;
import com.grahambartley.nightborn.mob.combat.WardStandOff;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.skill.PowerBar;
import com.grahambartley.nightborn.skill.PowerLayout;
import com.grahambartley.nightborn.skill.PowerUse;
import com.grahambartley.nightborn.skill.Powers;
import com.grahambartley.nightborn.skill.Skill;
import com.grahambartley.nightborn.skill.SkillAttachment;
import com.grahambartley.nightborn.skill.Skills;
import com.grahambartley.nightborn.vampire.Vampires;
import com.grahambartley.nightborn.ward.CrucifixRaising;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.command.argument.EntityAnchorArgumentType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registry;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;

final class PlayerPilot {

  static final String ATTACK = "attack";
  static final String FIRE_OFF_HAND = "fire off hand";
  static final float CLOSE_ENOUGH = 0.8F;

  private final BalancePlayer player;
  private final Reflex reflex;
  private LivingEntity target;

  PlayerPilot(final BalancePlayer player, final int skill) {
    this.player = player;
    this.reflex = new Reflex(skill, player.getRandom()::nextDouble);
  }

  BalancePlayer player() {
    return player;
  }

  Optional<LivingEntity> target() {
    return Optional.ofNullable(target);
  }

  void tick(final List<LivingEntity> foes) {
    if (player.isAlive() && !player.isRemoved()) {
      steer(foes);
    }
    player.playerTick();
  }

  private void steer(final List<LivingEntity> foes) {
    target =
        foes.stream()
            .filter(foe -> foe.isAlive() && !foe.isRemoved())
            .min(Comparator.comparingDouble(player::squaredDistanceTo))
            .orElse(null);
    if (target == null) {
      player.forwardSpeed = 0.0F;
      return;
    }
    PlayerFighters.rearm(player);
    PlayerFighters.grip(player, Vampires.isVampire(target) && Downed.helpless(target));
    player.lookAt(EntityAnchorArgumentType.EntityAnchor.EYES, target.getEyePos());
    player.setHeadYaw(player.getYaw());
    player.setBodyYaw(player.getYaw());
    final boolean inReach = player.canInteractWithEntity(target, 0.0);
    final boolean close =
        player.canInteractWithEntity(
            target, -player.getEntityInteractionRange() * (1 - CLOSE_ENOUGH));
    if (warded()) {
      player.forwardSpeed = -1.0F;
      usePowers();
      return;
    }
    player.forwardSpeed = close ? 0.0F : 1.0F;
    if (player.horizontalCollision && player.isOnGround()) {
      player.jump();
    }
    if (reflex.act(ATTACK, inReach && player.getAttackCooldownProgress(0.5F) >= 1.0F)) {
      attack();
    }
    offHand(inReach);
    usePowers();
  }

  private void offHand(final boolean inReach) {
    final ItemStack crossbow = player.getOffHandStack();
    if (crossbow.getItem() instanceof GunItem pistol) {
      offHandPistol(crossbow, pistol, inReach);
      return;
    }
    if (!(crossbow.getItem() instanceof HandCrossbowItem hand)) {
      return;
    }
    if (HandCrossbowItem.reloading(player)) {
      if (player.getItemUseTime() >= HandCrossbowItem.pullTicks(crossbow, player)) {
        player.stopUsingItem();
      }
      return;
    }
    final OffHandAim.Act act =
        OffHandAim.decide(
            HandCrossbowItem.loaded(crossbow),
            WindUps.windingUp(target),
            player.canSee(target),
            player.distanceTo(target) <= hand.getRange(),
            !player.getProjectileType(crossbow).isEmpty(),
            inReach);
    final boolean fires = reflex.act(FIRE_OFF_HAND, act == OffHandAim.Act.FIRE);
    if (fires || act == OffHandAim.Act.RELOAD) {
      final ActionResult result =
          player.interactionManager.interactItem(
              player, player.getServerWorld(), crossbow, Hand.OFF_HAND);
      if (result.shouldSwingHand()) {
        player.swingHand(Hand.OFF_HAND, true);
      }
    }
  }

  private void offHandPistol(final ItemStack gun, final GunItem pistol, final boolean inReach) {
    if (GunItem.reloading(player)) {
      if (GunItem.loaded(gun)) {
        player.stopUsingItem();
      }
      return;
    }
    final boolean loaded = GunItem.loaded(gun);
    final OffHandAim.Act act =
        OffHandAim.decide(
            loaded,
            WindUps.windingUp(target),
            player.canSee(target),
            player.distanceTo(target) <= pistol.getRange(),
            loaded || Reloader.canStart(player, gun),
            inReach);
    final boolean fires = reflex.act(FIRE_OFF_HAND, act == OffHandAim.Act.FIRE);
    if (fires || act == OffHandAim.Act.RELOAD) {
      player.interactionManager.interactItem(player, player.getServerWorld(), gun, Hand.OFF_HAND);
    }
  }

  private boolean warded() {
    return Vampires.isVampire(player)
        && target.isAlive()
        && WardStandOff.wards(
            CrucifixRaising.raised(target),
            player.canSee(target),
            player.distanceTo(target),
            ServerConfigService.current().wards().crucifixRange(),
            standOff());
  }

  private int standOff() {
    return AgeLadder.of(player.getRegistryManager())
        .rung(StageRanks.of(player))
        .map(rung -> rung.stage().combat().wardStandOff())
        .orElse(0);
  }

  private void attack() {
    final ActionResult result =
        AttackEntityCallback.EVENT
            .invoker()
            .interact(player, player.getWorld(), Hand.MAIN_HAND, target, null);
    if (result == ActionResult.PASS) {
      player.attack(target);
      player.swingHand(Hand.MAIN_HAND);
    }
  }

  private void usePowers() {
    final Registry<Skill> skills = Skills.skills(player.getRegistryManager()).orElse(null);
    final PowerLayout bar = PowerBar.layout(skills, SkillAttachment.owned(player));
    for (int slot = 0; slot < PowerBar.SLOTS; slot++) {
      final Optional<Identifier> power = bar.at(slot);
      final boolean ready =
          power.isPresent() && Powers.check(player, power.get()) == PowerUse.Verdict.READY;
      if (reflex.act("power " + slot, ready)) {
        Powers.use(player, slot);
      }
    }
  }
}
