package com.grahambartley.nightborn.gametest;

import com.grahambartley.nightborn.guild.GuildMobs;
import com.grahambartley.nightborn.guild.HunterEntity;
import com.grahambartley.nightborn.hunter.HunterAttributes;
import com.grahambartley.nightborn.mind.Charm;
import com.grahambartley.nightborn.mind.CharmDiscount;
import com.grahambartley.nightborn.mind.CommandOrder;
import com.grahambartley.nightborn.mind.Commanded;
import com.grahambartley.nightborn.mind.Commands;
import com.grahambartley.nightborn.mind.Gazes;
import com.grahambartley.nightborn.mind.Mesmerise;
import com.grahambartley.nightborn.mind.MesmeriseRules;
import com.grahambartley.nightborn.mind.MindEffect;
import com.grahambartley.nightborn.mind.MindFeatures;
import com.grahambartley.nightborn.mind.MindTies;
import com.grahambartley.nightborn.mob.NightbornMobs;
import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.mob.brain.Disposition;
import com.grahambartley.nightborn.mob.brain.PowerChoice;
import com.grahambartley.nightborn.mob.brain.Think;
import com.grahambartley.nightborn.mob.combat.MobFighting;
import com.grahambartley.nightborn.skill.PowerUse;
import com.grahambartley.nightborn.skill.Powers;
import java.util.List;
import java.util.Optional;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.command.argument.EntityAnchorArgumentType;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.passive.HorseEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.BeforeBatch;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.VillagerProfession;

public class MindGameTest implements FabricGameTest {

  static final String ARENA = "nightborn:vampire_arena";
  static final String BATCH = "minds";
  static final int LANDED = TestPlayers.READY + NobleSkills.STARE_TICKS + 3;

  @BeforeBatch(batchId = BATCH)
  public void clearGazes(final ServerWorld world) {
    Gazes.clearAll();
  }

  private static VillagerEntity stillVillager(final TestContext context, final BlockPos at) {
    final VillagerEntity villager = context.spawnEntity(EntityType.VILLAGER, at);
    villager.setAiDisabled(true);
    return villager;
  }

  @GameTest(templateName = ARENA, batchId = BATCH, tickLimit = LANDED + 5)
  public void aPlayerStaringAtAVillagerMesmerisesIt(final TestContext context) {
    final ServerPlayerEntity vampire = TestPlayers.vampire(context, new BlockPos(1, 2, 4));
    final VillagerEntity villager = stillVillager(context, new BlockPos(6, 2, 4));
    NobleSkills.learn(vampire, NobleSkills.MESMERISE);
    context.runAtEveryTick(
        () -> vampire.lookAt(EntityAnchorArgumentType.EntityAnchor.EYES, villager.getEyePos()));
    context.runAtTick(
        TestPlayers.READY,
        () ->
            context.assertEquals(
                Powers.cast(vampire, NobleSkills.MESMERISE),
                PowerUse.Verdict.READY,
                "the power was cast at the villager"));
    context.runAtTick(
        TestPlayers.READY + NobleSkills.STARE_TICKS - 5,
        () -> context.assertFalse(MindTies.mesmerised(villager), "a glance is not a stare"));
    context.runAtTick(
        LANDED,
        () -> {
          context.assertTrue(
              MindTies.mesmerisedBy(villager, vampire), "the stare mesmerised the villager");
          TestPlayers.finish(context, vampire);
        });
  }

  @GameTest(templateName = ARENA, batchId = BATCH, tickLimit = LANDED + 5)
  public void aWallBlocksTheGaze(final TestContext context) {
    final ServerPlayerEntity vampire = TestPlayers.vampire(context, new BlockPos(1, 2, 4));
    final VillagerEntity villager = stillVillager(context, new BlockPos(6, 2, 4));
    NobleSkills.learn(vampire, NobleSkills.MESMERISE);
    context.setBlockState(new BlockPos(3, 2, 4), Blocks.STONE);
    context.setBlockState(new BlockPos(3, 3, 4), Blocks.STONE);
    context.runAtEveryTick(
        () -> vampire.lookAt(EntityAnchorArgumentType.EntityAnchor.EYES, villager.getEyePos()));
    context.runAtTick(
        TestPlayers.READY,
        () ->
            context.assertEquals(
                Powers.cast(vampire, NobleSkills.MESMERISE),
                PowerUse.Verdict.UNSEEN,
                "nothing can be mesmerised through a wall"));
    context.runAtTick(
        LANDED,
        () -> {
          context.assertFalse(
              MindTies.mesmerised(villager), "the villager behind the wall is free");
          TestPlayers.finish(context, vampire);
        });
  }

  @GameTest(templateName = ARENA, batchId = BATCH, tickLimit = TestPlayers.READY + 10)
  public void aMesmerisedHorseIsStilledWhileAnotherIsNot(final TestContext context) {
    final ServerPlayerEntity vampire = TestPlayers.vampire(context, new BlockPos(4, 2, 7));
    final HorseEntity held = context.spawnEntity(EntityType.HORSE, new BlockPos(1, 2, 1));
    final HorseEntity free = context.spawnEntity(EntityType.HORSE, new BlockPos(1, 2, 4));
    held.setAiDisabled(true);
    free.setAiDisabled(true);
    context.runAtTick(
        TestPlayers.READY,
        () -> {
          Mesmerise.land(vampire, held, NobleSkills.power(context));
          context.assertTrue(MindFeatures.stilled(held), "the mesmerised horse should be stilled");
          context.assertFalse(MindFeatures.stilled(free), "the free horse should not be stilled");
          TestPlayers.finish(context, vampire);
        });
  }

  @GameTest(templateName = ARENA, batchId = BATCH, tickLimit = TestPlayers.READY + 20)
  public void aMesmerisedMobDropsItsTargetAndCannotHurtAnyone(final TestContext context) {
    final ServerPlayerEntity vampire = TestPlayers.vampire(context, new BlockPos(1, 2, 1));
    final ZombieEntity zombie = context.spawnEntity(EntityType.ZOMBIE, new BlockPos(4, 2, 4));
    zombie.setAiDisabled(true);
    final VillagerEntity villager = stillVillager(context, new BlockPos(7, 2, 7));
    context.runAtTick(
        TestPlayers.READY,
        () -> {
          zombie.setTarget(villager);
          Mesmerise.land(vampire, zombie, NobleSkills.power(context));
          context.assertTrue(zombie.getTarget() == null, "the mob let go of its target");
          final float before = villager.getHealth();
          zombie.tryAttack(villager);
          context.assertEquals(
              villager.getHealth(), before, "a mesmerised mob's blow does nothing");
          TestPlayers.finish(context, vampire);
        });
  }

  @GameTest(templateName = ARENA, batchId = BATCH, tickLimit = TestPlayers.READY + 10)
  public void aMesmerisedMobIsHeldInPlaceWhileAFreeOneKeepsItsStride(final TestContext context) {
    final ServerPlayerEntity vampire = TestPlayers.vampire(context, new BlockPos(1, 2, 1));
    final ZombieEntity held = context.spawnEntity(EntityType.ZOMBIE, new BlockPos(4, 2, 4));
    final ZombieEntity free = context.spawnEntity(EntityType.ZOMBIE, new BlockPos(6, 2, 6));
    held.setAiDisabled(true);
    free.setAiDisabled(true);
    context.runAtTick(
        TestPlayers.READY,
        () -> {
          Mesmerise.land(vampire, held, NobleSkills.power(context));
          for (final ZombieEntity walker : List.of(held, free)) {
            walker.setForwardSpeed(1.0F);
            walker.setSidewaysSpeed(1.0F);
            walker.setUpwardSpeed(1.0F);
          }
          context.assertTrue(MindFeatures.hold(held), "the mesmerised mob skips its own thinking");
          context.assertEquals(held.forwardSpeed, 0.0F, "it stops walking forward");
          context.assertEquals(held.sidewaysSpeed, 0.0F, "it stops stepping sideways");
          context.assertEquals(held.upwardSpeed, 0.0F, "it stops rising");
          context.assertFalse(MindFeatures.hold(free), "a free mob keeps thinking for itself");
          context.assertEquals(free.forwardSpeed, 1.0F, "and keeps walking");
          TestPlayers.finish(context, vampire);
        });
  }

  @GameTest(templateName = ARENA, batchId = BATCH, tickLimit = LANDED + 5)
  public void aVampireMobMesmerisesAPlayerWhoIsSlowedAndCannotStrikeIt(final TestContext context) {
    final ServerPlayerEntity human = TestPlayers.human(context, new BlockPos(1, 2, 4));
    final VampireEntity vampire = context.spawnEntity(NightbornMobs.VAMPIRE, new BlockPos(6, 2, 4));
    final ZombieEntity bystander = context.spawnEntity(EntityType.ZOMBIE, new BlockPos(1, 2, 1));
    bystander.setAiDisabled(true);
    vampire.setAiDisabled(true);
    NobleSkills.learn(vampire, NobleSkills.MESMERISE);
    context.runAtTick(
        TestPlayers.READY,
        () -> {
          vampire.setTarget(human);
          context.assertEquals(
              Powers.cast(vampire, NobleSkills.MESMERISE),
              PowerUse.Verdict.READY,
              "the vampire mob cast the same power a player does");
        });
    context.runAtTick(
        LANDED,
        () -> {
          context.assertTrue(MindTies.mesmerisedBy(human, vampire), "the player is mesmerised");
          context.assertTrue(
              human.hasStatusEffect(StatusEffects.SLOWNESS), "a mesmerised player is slowed");
          context.assertFalse(MindFeatures.stilled(human), "a mesmerised player is never frozen");
          context.assertFalse(
              vampire.damage(human.getDamageSources().playerAttack(human), 4.0F),
              "the player cannot strike the vampire that mesmerised them");
          context.assertTrue(
              bystander.damage(human.getDamageSources().playerAttack(human), 1.0F),
              "the player can still strike anything else");
          TestPlayers.finish(context, human);
        });
  }

  @GameTest(templateName = EMPTY_STRUCTURE, batchId = BATCH)
  public void bossesCannotBeMesmerised(final TestContext context) {
    for (final EntityType<?> boss :
        new EntityType<?>[] {EntityType.WITHER, EntityType.ENDER_DRAGON, EntityType.WARDEN}) {
      context.assertTrue(boss.isIn(Mesmerise.UNMESMERISABLE), boss.getUntranslatedName());
    }
    context.assertFalse(
        EntityType.VILLAGER.isIn(Mesmerise.UNMESMERISABLE), "a villager can be mesmerised");
    context.complete();
  }

  @GameTest(templateName = ARENA, batchId = BATCH, tickLimit = TestPlayers.READY + 5)
  public void aCharmedVillagerTradesAtAHerosPrice(final TestContext context) {
    final ServerPlayerEntity vampire = TestPlayers.vampire(context, new BlockPos(1, 2, 4));
    final VillagerEntity villager = stillVillager(context, new BlockPos(3, 2, 4));
    villager.setVillagerData(villager.getVillagerData().withProfession(VillagerProfession.FARMER));
    NobleSkills.learn(vampire, NobleSkills.MESMERISE, NobleSkills.SILVER_TONGUE);
    context.runAtTick(
        TestPlayers.READY,
        () -> {
          Mesmerise.land(vampire, villager, NobleSkills.power(context));
          UseEntityCallback.EVENT
              .invoker()
              .interact(vampire, context.getWorld(), Hand.MAIN_HAND, villager, null);
          context.assertTrue(
              villager.hasStatusEffect(MindEffect.CHARMED), "talking to it charmed the villager");
          final TradeOffer offer = villager.getOffers().get(0);
          offer.clearSpecialPrice();
          Charm.discount(villager, vampire);
          context.assertEquals(
              offer.getSpecialPrice(),
              -CharmDiscount.cut(offer.getOriginalFirstBuyItem().getCount(), 1),
              "the charmed price matches a hero's");
          TestPlayers.finish(context, vampire);
        });
  }

  @GameTest(templateName = ARENA, batchId = BATCH, tickLimit = TestPlayers.READY + 50)
  public void aMesmerisedCreeperLetsItsFuseGoOut(final TestContext context) {
    final ServerPlayerEntity vampire = TestPlayers.vampire(context, new BlockPos(1, 2, 1));
    final CreeperEntity creeper = context.spawnEntity(EntityType.CREEPER, new BlockPos(5, 2, 5));
    creeper.setAiDisabled(true);
    context.runAtTick(
        TestPlayers.READY,
        () -> {
          creeper.setFuseSpeed(1);
          Mesmerise.land(vampire, creeper, NobleSkills.power(context));
        });
    context.runAtTick(
        TestPlayers.READY + 45,
        () -> {
          context.assertTrue(creeper.isAlive(), "the creeper never went off");
          context.assertEquals(creeper.getFuseSpeed(), -1, "its fuse went out");
          TestPlayers.finish(context, vampire);
        });
  }

  @GameTest(templateName = ARENA, batchId = "command-two-hunters", tickLimit = 20)
  public void aVampireMobCommandsAHeldHunterAgainstTheOther(final TestContext context) {
    final VampireEntity vampire = commander(context);
    final HunterEntity held = heldHunter(context, vampire, new BlockPos(4, 2, 4));
    final HunterEntity other = stillHunter(context, new BlockPos(7, 2, 4));
    vampire.setTarget(held);
    context.assertTrue(
        commandScore(vampire).orElse(0.0) > 0.0, "it weighs Command with another hunter near");
    context.assertEquals(
        Powers.cast(vampire, NobleSkills.COMMAND), PowerUse.Verdict.READY, "command cast");
    final Commanded order = held.getAttached(Commands.TYPE);
    context.assertTrue(order != null, "the held hunter is under orders");
    context.assertEquals(order.order(), CommandOrder.ATTACK, "it is sent to fight");
    context.assertEquals(
        order.foe().orElse(null), other.getUuid(), "it is sent against the other hunter");
    context.complete();
  }

  @GameTest(templateName = ARENA, batchId = "command-one-hunter", tickLimit = 20)
  public void aVampireMobAloneWithOneHunterDoesNotCommandIt(final TestContext context) {
    final VampireEntity vampire = commander(context);
    final HunterEntity held = heldHunter(context, vampire, new BlockPos(4, 2, 4));
    vampire.setTarget(held);
    context.assertTrue(
        commandScore(vampire).isEmpty(), "Command is not weighed with no other foe to send");
    context.assertEquals(
        Powers.cast(vampire, NobleSkills.COMMAND),
        PowerUse.Verdict.NO_SUBJECT,
        "Command has nothing to send the hunter against");
    context.assertFalse(Commands.commanded(held), "the hunter is never ordered");
    context.complete();
  }

  private static VampireEntity commander(final TestContext context) {
    final VampireEntity vampire = context.spawnEntity(NightbornMobs.VAMPIRE, new BlockPos(1, 2, 4));
    vampire.setAiDisabled(true);
    vampire.becomeStage(Identifier.of("nightborn", "ancient"));
    NobleSkills.learn(vampire, NobleSkills.MESMERISE, NobleSkills.COMMAND);
    return vampire;
  }

  private static HunterEntity stillHunter(final TestContext context, final BlockPos at) {
    final HunterEntity hunter = context.spawnEntity(GuildMobs.HUNTER, at);
    hunter.setAiDisabled(true);
    return hunter;
  }

  private static HunterEntity heldHunter(
      final TestContext context, final VampireEntity vampire, final BlockPos at) {
    final HunterEntity hunter = stillHunter(context, at);
    final EntityAttributeInstance resistance =
        hunter.getAttributeInstance(HunterAttributes.MESMERISE_RESISTANCE);
    if (resistance != null) {
      resistance.clearModifiers();
      resistance.setBaseValue(0.0);
    }
    context.assertEquals(
        Mesmerise.land(vampire, hunter, NobleSkills.power(context)),
        MesmeriseRules.Outcome.MESMERISED,
        "the hunter is held");
    return hunter;
  }

  private static Optional<Double> commandScore(final VampireEntity vampire) {
    vampire
        .mobFighting()
        .tick(
            vampire,
            MobFighting.Engagement.FIGHTING,
            () -> vampire.stage().combat().mind(() -> Disposition.EVEN),
            vampire.stage().combat().bloodFloor());
    return vampire
        .mobFighting()
        .lastThink()
        .map(Think::ranked)
        .flatMap(
            ranked ->
                ranked.stream()
                    .filter(scored -> scored.option().id().equals(NobleSkills.COMMAND))
                    .map(PowerChoice.Scored::score)
                    .findFirst());
  }
}
