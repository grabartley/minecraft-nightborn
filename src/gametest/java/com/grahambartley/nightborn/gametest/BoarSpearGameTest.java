package com.grahambartley.nightborn.gametest;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.faction.FeudScale;
import com.grahambartley.nightborn.guild.GuildMobs;
import com.grahambartley.nightborn.guild.HunterEntity;
import com.grahambartley.nightborn.hold.Holds;
import com.grahambartley.nightborn.mob.NightbornMobs;
import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.skill.PouncePower;
import com.grahambartley.nightborn.skill.Pounces;
import com.grahambartley.nightborn.slayer.Charges;
import com.grahambartley.nightborn.trick.Braces;
import com.grahambartley.nightborn.trick.FormChanges;
import com.grahambartley.nightborn.trick.TrickComponents;
import com.grahambartley.nightborn.trick.TrickForm;
import com.grahambartley.nightborn.trick.TrickItems;
import com.grahambartley.nightborn.trick.TrickStamp;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class BoarSpearGameTest implements FabricGameTest {

  static final String ARENA = "nightborn:vampire_arena";
  static final int START = 5;
  static final int CHANGE_TICKS = 6;
  static final int REST_TICKS = 80;
  static final int STAGGER_TICKS = 50;
  static final float BRACE_DAMAGE = 7.0F;
  static final float VAMPIRE_DAMAGE = 2.0F;
  static final BlockPos HOLDER = new BlockPos(3, 2, 2);
  static final BlockPos IN_FRONT = new BlockPos(3, 2, 4);

  private static ItemStack arm(final LivingEntity fighter, final Item item, final TrickForm form) {
    final ItemStack weapon = new ItemStack(item);
    weapon.set(TrickComponents.FORM, form);
    TrickStamp.stamp(weapon, fighter.getRegistryManager());
    fighter.equipStack(EquipmentSlot.MAINHAND, weapon);
    reapply(fighter, weapon);
    return weapon;
  }

  private static void reapply(final LivingEntity fighter, final ItemStack weapon) {
    weapon.applyAttributeModifiers(
        EquipmentSlot.MAINHAND,
        (attribute, modifier) -> {
          if (fighter.getAttributes().hasAttribute(attribute)) {
            fighter.getAttributeInstance(attribute).overwritePersistentModifier(modifier);
          }
        });
  }

  private static ServerPlayerEntity braced(final TestContext context) {
    final ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
    final Vec3d at = context.getAbsolute(Vec3d.ofBottomCenter(HOLDER));
    player.refreshPositionAndAngles(at.x, at.y, at.z, 0.0F, 0.0F);
    player.setHeadYaw(0.0F);
    arm(player, TrickItems.BOAR_SPEAR, TrickForm.LONG);
    return player;
  }

  private static VampireEntity charger(
      final TestContext context, final BlockPos at, final LivingEntity holder) {
    final VampireEntity vampire = context.spawnEntity(NightbornMobs.VAMPIRE, at);
    vampire.setAiDisabled(true);
    vampire.getAttributeInstance(EntityAttributes.GENERIC_ARMOR).setBaseValue(0.0);
    vampire.setTarget(holder);
    return vampire;
  }

  private static void charge(final VampireEntity vampire, final Vec3d velocity) {
    Charges.start(vampire);
    vampire.setVelocity(velocity);
  }

  private static float expected(final LivingEntity holder, final VampireEntity vampire) {
    final DamageSource source =
        holder instanceof PlayerEntity player
            ? holder.getDamageSources().playerAttack(player)
            : holder.getDamageSources().mobAttack(holder);
    return FeudScale.scale(vampire, source, BRACE_DAMAGE + VAMPIRE_DAMAGE);
  }

  private static void assertHurt(
      final TestContext context,
      final LivingEntity holder,
      final VampireEntity vampire,
      final float before) {
    final float expected = expected(holder, vampire);
    context.assertTrue(
        Math.abs(before - vampire.getHealth() - expected) < 0.01F,
        "the spear deals 6 and 2 more to a vampire, "
            + expected
            + " after the feud scale, took "
            + (before - vampire.getHealth()));
  }

  private static void assertStopped(
      final TestContext context,
      final LivingEntity holder,
      final VampireEntity vampire,
      final float before) {
    assertHurt(context, holder, vampire, before);
    context.assertTrue(Holds.staggered(vampire), "the vampire is staggered");
    context.assertTrue(vampire.getVelocity().horizontalLength() < 1.0E-6, "the charge stops");
    context.assertFalse(Charges.charging(vampire, 10), "the charge is spent");
  }

  @GameTest(templateName = ARENA, tickLimit = START + 5)
  public void aBracedHolderCannotSprint(final TestContext context) {
    final ServerPlayerEntity player = braced(context);
    context.runAtTick(
        START,
        () -> {
          player.setSprinting(true);
          context.assertFalse(player.isSprinting(), "a braced holder cannot sprint");
          arm(player, TrickItems.BOAR_SPEAR, TrickForm.SHORT);
          player.setSprinting(true);
          context.assertTrue(player.isSprinting(), "the short form lets the holder sprint");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + STAGGER_TICKS + 5)
  public void aLeapFromTheFrontIsStoppedHurtAndStaggeredForTwoAndAHalfSeconds(
      final TestContext context) {
    final ServerPlayerEntity player = braced(context);
    final VampireEntity vampire = charger(context, IN_FRONT, player);
    context.runAtTick(
        START,
        () -> {
          final float before = vampire.getHealth();
          charge(vampire, new Vec3d(0.0, 0.4, -1.2));
          Braces.tick(player);
          assertStopped(context, player, vampire, before);
        });
    context.runAtTick(
        START + STAGGER_TICKS - 1,
        () ->
            context.assertTrue(
                Holds.staggered(vampire), "still staggered just before 2.5 seconds"));
    context.runAtTick(
        START + STAGGER_TICKS + 1,
        () -> {
          context.assertFalse(Holds.staggered(vampire), "the stagger ends after 2.5 seconds");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + 10)
  public void aPounceThatLandsOnTheBraceIsStoppedAndPinsNoOne(final TestContext context) {
    final ServerPlayerEntity player = braced(context);
    final VampireEntity vampire = charger(context, new BlockPos(3, 2, 3), player);
    final float[] before = {0.0F};
    context.runAtTick(
        START,
        () -> {
          before[0] = vampire.getHealth();
          Charges.start(vampire);
          Pounces.start(vampire, player, new PouncePower(8.0F, 40, 20));
        });
    context.runAtTick(
        START + 3,
        () -> {
          assertHurt(context, player, vampire, before[0]);
          context.assertTrue(Holds.staggered(vampire), "the pouncer is staggered");
          context.assertFalse(Holds.pinned(player), "the holder is not pinned");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + REST_TICKS + 10)
  public void theBraceStopsAtMostOneChargeEveryFourSeconds(final TestContext context) {
    final ServerPlayerEntity player = braced(context);
    final VampireEntity first = charger(context, IN_FRONT, player);
    final VampireEntity second = charger(context, new BlockPos(2, 2, 4), player);
    final float[] before = {0.0F};
    context.runAtTick(
        START,
        () -> {
          charge(first, new Vec3d(0.0, 0.4, -1.2));
          Braces.tick(player);
          context.assertTrue(Holds.staggered(first), "the first charge is stopped");
        });
    context.runAtTick(
        START + REST_TICKS - 5,
        () -> {
          before[0] = second.getHealth();
          charge(second, new Vec3d(0.0, 0.4, -1.2));
          Braces.tick(player);
          context.assertEquals(
              second.getHealth(), before[0], "a charge inside the rest is not hurt");
          context.assertFalse(Holds.staggered(second), "a charge inside the rest is not stopped");
        });
    context.runAtTick(
        START + REST_TICKS + 1,
        () -> {
          charge(second, new Vec3d(0.0, 0.4, -1.2));
          Braces.tick(player);
          context.assertTrue(Holds.staggered(second), "after four seconds the brace stops again");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + CHANGE_TICKS + 10)
  public void aHunterLetsItsSpearOutAndItsBraceStopsALeap(final TestContext context) {
    final HunterEntity hunter = context.spawnEntity(GuildMobs.HUNTER, HOLDER);
    hunter.setAiDisabled(true);
    TestHunters.unskilled(context, hunter);
    hunter.refreshPositionAndAngles(hunter.getX(), hunter.getY(), hunter.getZ(), 0.0F, 0.0F);
    hunter.setHeadYaw(0.0F);
    hunter.setBodyYaw(0.0F);
    arm(hunter, TrickItems.BOAR_SPEAR, TrickForm.SHORT);
    final VampireEntity vampire = charger(context, IN_FRONT, hunter);
    final float[] before = {0.0F};
    context.runAtTick(START, () -> FormChanges.press(hunter));
    context.runAtTick(
        START + CHANGE_TICKS + 2,
        () -> {
          context.assertEquals(
              TrickComponents.form(hunter.getMainHandStack()),
              TrickForm.LONG,
              "the hunter let its spear out");
          context.assertTrue(Braces.braced(hunter), "the hunter is braced");
          before[0] = vampire.getHealth();
          charge(vampire, new Vec3d(0.0, 0.4, -1.2));
        });
    context.runAtTick(
        START + CHANGE_TICKS + 4,
        () -> {
          assertHurt(context, hunter, vampire, before[0]);
          context.assertTrue(Holds.staggered(vampire), "the leaper is staggered");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + 5)
  public void aHunterCampChestCanHoldTheSpearPattern(final TestContext context) {
    context.runAtTick(
        START,
        () -> {
          final LootTable loot =
              context
                  .getWorld()
                  .getServer()
                  .getReloadableRegistries()
                  .getLootTable(
                      RegistryKey.of(
                          RegistryKeys.LOOT_TABLE,
                          Identifier.of(Nightborn.MOD_ID, "chests/hunter_camp")));
          int found = 0;
          for (long seed = 0; seed < 400; seed++) {
            found +=
                loot
                    .generateLoot(
                        new LootContextParameterSet.Builder(context.getWorld())
                            .add(LootContextParameters.ORIGIN, context.getAbsolute(Vec3d.ZERO))
                            .build(LootContextTypes.CHEST),
                        seed)
                    .stream()
                    .filter(stack -> stack.isOf(TrickItems.BOAR_SPEAR_PATTERN))
                    .mapToInt(ItemStack::getCount)
                    .sum();
          }
          context.assertTrue(
              found >= 5 && found <= 40,
              "about one camp chest in twenty holds the pattern, found " + found + " in 400");
          context.complete();
        });
  }
}
