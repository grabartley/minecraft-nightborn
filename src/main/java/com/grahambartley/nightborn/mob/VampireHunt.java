package com.grahambartley.nightborn.mob;

import com.grahambartley.nightborn.batform.BatForm;
import com.grahambartley.nightborn.blood.BloodValue;
import com.grahambartley.nightborn.config.NightbornConfig;
import com.grahambartley.nightborn.downed.Downed;
import com.grahambartley.nightborn.faction.Feud;
import com.grahambartley.nightborn.house.MemberLife;
import com.grahambartley.nightborn.mob.combat.Grudge;
import com.grahambartley.nightborn.mob.court.CourtHead;
import com.grahambartley.nightborn.mob.court.CourtOrders;
import com.grahambartley.nightborn.mob.court.Leadership;
import com.grahambartley.nightborn.mob.court.Tribute;
import com.grahambartley.nightborn.mob.home.HomeLife;
import com.grahambartley.nightborn.mob.home.Housemates;
import com.grahambartley.nightborn.mob.home.MobBlood;
import com.grahambartley.nightborn.mob.home.NightRoutine;
import com.grahambartley.nightborn.mob.stage.StageCourt;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.thrall.ThrallEntity;
import com.grahambartley.nightborn.vampire.Vampires;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.Difficulty;

public final class VampireHunt {

  private final MobBlood blood;
  private final HomeLife homeLife;
  private final Grudge grudge = new Grudge();

  public VampireHunt(final MobBlood blood, final HomeLife homeLife) {
    this.blood = blood;
    this.homeLife = homeLife;
  }

  public static boolean hunts(
      final boolean downed,
      final BooleanSupplier sleeping,
      final BooleanSupplier prey,
      final BooleanSupplier spared,
      final BooleanSupplier dropsPursuit) {
    return !downed
        && !sleeping.getAsBoolean()
        && prey.getAsBoolean()
        && !spared.getAsBoolean()
        && !dropsPursuit.getAsBoolean();
  }

  public static boolean pressed(final boolean provoked, final boolean onSight) {
    return provoked || onSight;
  }

  public static boolean letsGo(final boolean downed, final BooleanSupplier dropsPursuit) {
    return downed || dropsPursuit.getAsBoolean();
  }

  public boolean hunts(final VampireEntity vampire, final LivingEntity target) {
    return hunts(
        Downed.state(vampire) != null,
        vampire::isSleeping,
        () -> Prey.isPrey(target),
        () ->
            Prey.spared(
                vampire.getWorld().getDifficulty() == Difficulty.PEACEFUL,
                target instanceof PlayerEntity,
                target instanceof ThrallEntity thrall
                    && Housemates.share(thrall.house(), vampire.homeLife().home())),
        () -> Hunting.dropsTarget(pursuit(vampire, target, false)));
  }

  public void tick(final VampireEntity vampire, final Runnable setOutToFeed) {
    final NightbornConfig config = ServerConfigService.current();
    final boolean downed = Downed.state(vampire) != null;
    grudge.update(vampire, downed);
    final LivingEntity target = vampire.getTarget();
    if (target != null
        && letsGo(
            downed,
            () ->
                Hunting.dropsTarget(
                    pursuit(
                        vampire,
                        target,
                        pressed(
                            Grudge.provoked(grudge.against(target), Prey.isPrey(target)),
                            vampire.attacksOnSight(target)))))) {
      grudge.forgive(target);
      vampire.setTarget(null);
    }
    final Optional<StageCourt> court = CourtHead.own(vampire);
    homeLife.tick(
        vampire,
        vampire.hungry(),
        grudge.held(),
        config,
        Leadership.outingChance(
            court.isPresent(),
            court.map(StageCourt::outingChance).orElse(0),
            config.mobs().vampireOutingChance()),
        () ->
            Leadership.awaitsOrders(
                court.isEmpty() && CourtHead.courtOf(vampire).isPresent(),
                vampire.age % CourtOrders.ORDER_TICKS == 0,
                CourtHead.over(vampire).filter(found -> !found.head().isSleeping()).isPresent()),
        () -> {
          setOutToFeed.run();
          CourtOrders.escort(vampire);
        });
    CourtOrders.tick(vampire);
  }

  public void provokedBy(final LivingEntity attacker) {
    grudge.provoke(attacker);
  }

  public boolean attack(
      final VampireEntity vampire, final Entity target, final BooleanSupplier strike) {
    if (BatForm.isBat(vampire) || Downed.state(vampire) != null) {
      return false;
    }
    return feeds(vampire, target) ? bite(vampire, target) : strike.getAsBoolean();
  }

  boolean feeds(final VampireEntity vampire, final Entity target) {
    return target instanceof LivingEntity victim
        && Prey.feeds(
            grudge.against(victim) || vampire.getAttacker() == victim,
            Feud.side(victim) == Feud.Side.HUNTERS,
            Prey.isPrey(victim));
  }

  public boolean bite(final VampireEntity vampire, final Entity target) {
    if (BatForm.isBat(vampire)
        || !(target instanceof LivingEntity victim)
        || !Prey.mayBite(
            Downed.state(vampire) != null,
            Vampires.isVampire(victim),
            Prey.isPrey(victim),
            victim == vampire.getTarget() || victim == vampire.getAttacker())) {
      return false;
    }
    vampire.hiss();
    final NightbornConfig config = ServerConfigService.current();
    final float before = victim.getHealth();
    final boolean out = homeLife.out(vampire, vampire.hungry());
    final boolean bitten =
        MobBite.bite(
            vampire,
            victim,
            (float) vampire.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE),
            MobSounds.VAMPIRE_BITE);
    if (bitten) {
      vampire.onAttacking(victim);
      if (Prey.hasDrinkableBlood(victim)) {
        blood.drink(vampire, victim, BloodValue.taken(before, victim.getHealth()), config);
        MemberLife.fed(vampire, victim, out);
        final long night = NightRoutine.night(vampire.getWorld().getTimeOfDay());
        if (Tribute.carries(vampire.householdLife().orderedOutOn(night), out)) {
          vampire.householdLife().carryTribute(night);
        }
      }
    }
    return bitten;
  }

  private Hunting.Pursuit pursuit(
      final VampireEntity vampire, final LivingEntity target, final boolean provoked) {
    final NightbornConfig config = ServerConfigService.current();
    final boolean hungry = vampire.hungry();
    return new Hunting.Pursuit(
        Hunting.vampireHunts(vampire.getWorld()),
        hungry,
        ShadeRules.endangered(vampire),
        provoked,
        homeLife.outOfRange(vampire, target, provoked, hungry, config));
  }
}
