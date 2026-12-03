package com.grahambartley.nightborn.balance;

import com.grahambartley.nightborn.balance.Roster.Kind;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.CustomTestProvider;
import net.minecraft.test.TestContext;
import net.minecraft.test.TestFunction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

public class BalancePlayerGameTest implements FabricGameTest {

  private static final String ARENA = "nightborn:vampire_arena";
  private static final int READY_TICK = 40;
  private static final float SAME = 1.0E-4F;

  @CustomTestProvider
  public Collection<TestFunction> standsInForARealPlayer() {
    final List<TestFunction> tests = new ArrayList<>();
    for (int tier = 0; tier < Tier.STAGES.size(); tier++) {
      tests.add(
          test(
              Roster.player(Kind.VAMPIRE, Tier.stage(tier)), Roster.of(Kind.HUNTER, Tier.rank(3))));
      tests.add(
          test(
              Roster.player(Kind.HUNTER, Tier.rank(tier)), Roster.of(Kind.VAMPIRE, Tier.stage(3))));
    }
    return tests;
  }

  private static TestFunction test(final Roster player, final Roster foe) {
    return new TestFunction(
        "balance-player",
        "balanceplayergametest.standsin." + player.key(),
        ARENA,
        READY_TICK + 20,
        0L,
        true,
        context -> standsIn(context, player, foe));
  }

  private static void standsIn(final TestContext context, final Roster roster, final Roster foe) {
    final ServerPlayerEntity real = context.createMockCreativeServerPlayerInWorld();
    real.changeGameMode(GameMode.SURVIVAL);
    final BalancePlayer stand =
        PlayerFighters.enter(
            context.getWorld(), context.getAbsolute(new Vec3d(1.5, 2.0, 1.5)), 0.0F);
    final PlayerFighters.Build build = PlayerFighters.roll(stand, roster);
    PlayerFighters.become(real, roster, build);
    PlayerFighters.become(stand, roster, build);
    final MobEntity target =
        Fighters.spawn(
            context.getWorld(), foe, context.getAbsolute(new Vec3d(2.5, 2.0, 2.5)), 0.0F);
    target.setAiDisabled(true);
    context.runAtEveryTick(
        () -> {
          real.playerTick();
          stand.playerTick();
        });
    context.runAtTick(
        READY_TICK,
        () -> {
          try {
            compare(context, real, stand, target);
          } finally {
            PlayerFighters.leave(stand);
            PlayerFighters.leave(real);
          }
          context.complete();
        });
  }

  private static void compare(
      final TestContext context,
      final ServerPlayerEntity real,
      final BalancePlayer stand,
      final MobEntity target) {
    context.assertTrue(
        Math.abs(real.getMaxHealth() - stand.getMaxHealth()) < SAME,
        "max health " + real.getMaxHealth() + " against " + stand.getMaxHealth());
    context.assertTrue(
        Math.abs(real.getAttackCooldownProgressPerTick() - stand.getAttackCooldownProgressPerTick())
            < SAME,
        "attack interval "
            + real.getAttackCooldownProgressPerTick()
            + " against "
            + stand.getAttackCooldownProgressPerTick());
    final String before = facts(real, target);
    final float realBlow = blow(real, target);
    final float standBlow = blow(stand, target);
    context.assertTrue(
        realBlow > 0.0F,
        "the real player's blow lands: real "
            + realBlow
            + ", stand-in "
            + standBlow
            + ", "
            + before);
    context.assertTrue(
        Math.abs(realBlow - standBlow) < SAME, "damage " + realBlow + " against " + standBlow);
    final float realHurt = hurt(target, real);
    final float standHurt = hurt(target, stand);
    context.assertTrue(realHurt > 0.0F, "the real player takes the blow");
    context.assertTrue(
        Math.abs(realHurt - standHurt) < SAME,
        "damage taken " + realHurt + " against " + standHurt);
  }

  private static String facts(final ServerPlayerEntity player, final MobEntity target) {
    return "target alive "
        + target.isAlive()
        + " removed "
        + target.isRemoved()
        + " health "
        + target.getHealth()
        + " cooldown "
        + player.getAttackCooldownProgress(0.5F)
        + " holding "
        + player.getMainHandStack()
        + " player world "
        + player.getWorld().getRegistryKey().getValue()
        + " player alive "
        + player.isAlive()
        + " attackable "
        + target.isAttackable()
        + " invulnerable "
        + target.isInvulnerable()
        + " regen "
        + target.timeUntilRegen
        + " generic hit "
        + probe(target, target.getDamageSources().generic())
        + " player hit "
        + probe(target, target.getDamageSources().playerAttack(player));
  }

  private static String probe(final MobEntity target, final DamageSource source) {
    target.setHealth(target.getMaxHealth());
    target.timeUntilRegen = 0;
    final boolean landed = target.damage(source, 2.0F);
    final float lost = target.getMaxHealth() - target.getHealth();
    target.setHealth(target.getMaxHealth());
    target.timeUntilRegen = 0;
    return landed + "/" + lost;
  }

  private static float hurt(final MobEntity attacker, final ServerPlayerEntity victim) {
    victim.setHealth(victim.getMaxHealth());
    victim.timeUntilRegen = 0;
    victim.hurtTime = 0;
    attacker.tryAttack(victim);
    return victim.getMaxHealth() - victim.getHealth();
  }

  private static float blow(final ServerPlayerEntity attacker, final MobEntity target) {
    target.setHealth(target.getMaxHealth());
    target.timeUntilRegen = 0;
    target.hurtTime = 0;
    attacker.setPosition(target.getX() - 1.0, target.getY(), target.getZ());
    attacker.attack(target);
    return target.getMaxHealth() - target.getHealth();
  }
}
