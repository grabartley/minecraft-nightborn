package com.grahambartley.nightborn.gametest;

import com.grahambartley.nightborn.guild.GuildMobs;
import com.grahambartley.nightborn.guild.HunterEntity;
import com.grahambartley.nightborn.mob.NightbornMobs;
import com.grahambartley.nightborn.mob.VampireLordEntity;
import com.grahambartley.nightborn.skill.DamageTaken;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;

public class LordStandGameTest implements FabricGameTest {

  private static final String ARENA = GuildMasterFightGameTest.ARENA;
  private static final int SETTLED = 20;
  private static final float BLOW = 10.0F;

  private static HunterEntity hunter(final TestContext context, final BlockPos at) {
    final HunterEntity hunter = context.spawnEntity(GuildMobs.HUNTER, at);
    hunter.setAiDisabled(true);
    return hunter;
  }

  private static VampireLordEntity lord(final TestContext context) {
    final VampireLordEntity lord =
        context.spawnEntity(NightbornMobs.VAMPIRE_LORD, new BlockPos(4, 2, 4));
    lord.setAiDisabled(true);
    lord.becomeStage(VampireLordEntity.STAGE);
    return lord;
  }

  @GameTest(templateName = ARENA, batchId = "lord-sweep", tickLimit = SETTLED + 5)
  public void aLordsBlowLandsOnEveryFoeInItsReach(final TestContext context) {
    final VampireLordEntity lord = lord(context);
    final HunterEntity struck = hunter(context, new BlockPos(4, 2, 5));
    final HunterEntity beside = hunter(context, new BlockPos(5, 2, 4));
    final HunterEntity far = hunter(context, new BlockPos(4, 2, 9));
    context.runAtTick(
        SETTLED,
        () -> {
          struck.setTarget(lord);
          beside.setTarget(lord);
          far.setTarget(lord);
          lord.setTarget(struck);
          final float struckBefore = struck.getHealth();
          final float besideBefore = beside.getHealth();
          final float farBefore = far.getHealth();
          context.assertTrue(lord.tryAttack(struck), "the lord's blow lands");
          context.assertTrue(struck.getHealth() < struckBefore, "on the foe it struck at");
          context.assertTrue(beside.getHealth() < besideBefore, "and on the foe beside it");
          context.assertTrue(far.getHealth() == farBefore, "but not on one out of reach");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, batchId = "lord-beset", tickLimit = SETTLED + 5)
  public void aLordBesetByTwoTakesLessFromEachBlow(final TestContext context) {
    final VampireLordEntity lord = lord(context);
    final HunterEntity first = hunter(context, new BlockPos(4, 2, 6));
    final HunterEntity second = hunter(context, new BlockPos(6, 2, 4));
    context.runAtTick(
        SETTLED,
        () -> {
          first.setTarget(lord);
          final DamageSource blow = first.getDamageSources().mobAttack(first);
          final DamageSource fire = lord.getDamageSources().onFire();
          final float alone = DamageTaken.scale(lord, blow, BLOW);
          final float burnt = DamageTaken.scale(lord, fire, BLOW);
          second.setTarget(lord);
          final float beset = DamageTaken.scale(lord, blow, BLOW);
          context.assertTrue(
              Math.abs(beset - alone * lord.stage().body().besetScale(2)) < 0.001F && beset < alone,
              "a second foe cuts what a blow lands, from " + alone + " to " + beset);
          context.assertEquals(
              DamageTaken.scale(lord, fire, BLOW), burnt, "fire burns it as much as before");
          context.complete();
        });
  }
}
