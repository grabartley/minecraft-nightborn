package com.grahambartley.nightborn.gametest;

import com.grahambartley.nightborn.guild.GuildMobs;
import com.grahambartley.nightborn.guild.HunterEntity;
import com.grahambartley.nightborn.mob.NightbornMobs;
import com.grahambartley.nightborn.mob.VampireEntity;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.Vec3d;

public class StrikeReachGameTest implements FabricGameTest {

  static final Vec3d FOE = new Vec3d(4.5, 2.0, 4.5);
  static final Vec3d VAMPIRE_SPOT = new Vec3d(2.0, 2.0, 4.5);
  static final Vec3d HUNTER_SPOT = new Vec3d(4.5, 2.0, 7.0);
  static final Vec3d ZOMBIE_SPOT = new Vec3d(4.5, 2.0, 2.0);

  @GameTest(templateName = GoreGameTest.ARENA, tickLimit = 20)
  public void vampireAndHunterMobsStrikeFromAPlayersReachAndAZombieDoesNot(
      final TestContext context) {
    final VampireEntity foe = context.spawnEntity(NightbornMobs.VAMPIRE, FOE);
    final VampireEntity vampire = context.spawnEntity(NightbornMobs.VAMPIRE, VAMPIRE_SPOT);
    final HunterEntity hunter = context.spawnEntity(GuildMobs.HUNTER, HUNTER_SPOT);
    final ZombieEntity zombie = context.spawnEntity(EntityType.ZOMBIE, ZOMBIE_SPOT);
    foe.setAiDisabled(true);
    vampire.setAiDisabled(true);
    hunter.setAiDisabled(true);
    zombie.setAiDisabled(true);
    context.runAtTick(
        5,
        () -> {
          context.assertTrue(
              vampire.isInAttackRange(foe), "a vampire mob 2.5 blocks off should be in reach");
          context.assertTrue(
              hunter.isInAttackRange(foe), "a hunter mob 2.5 blocks off should be in reach");
          context.assertFalse(
              zombie.isInAttackRange(foe), "a zombie 2.5 blocks off should be out of reach");
          context.complete();
        });
  }
}
