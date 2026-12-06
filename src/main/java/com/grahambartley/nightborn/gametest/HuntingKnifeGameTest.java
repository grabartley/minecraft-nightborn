package com.grahambartley.nightborn.gametest;

import com.grahambartley.nightborn.gear.GearItems;
import com.grahambartley.nightborn.gear.WindowBlows;
import com.grahambartley.nightborn.guild.GuildMobs;
import com.grahambartley.nightborn.guild.HunterEntity;
import com.grahambartley.nightborn.hold.HoldKind;
import com.grahambartley.nightborn.hold.Holds;
import com.grahambartley.nightborn.mob.NightbornMobs;
import com.grahambartley.nightborn.mob.VampireEntity;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;

public class HuntingKnifeGameTest implements FabricGameTest {

  static final String ARENA = "nightborn:vampire_arena";
  static final int START = 5;
  static final int HELD_TICKS = 100;

  private static float blow(
      final TestContext context, final LivingEntity attacker, final VampireEntity vampire) {
    final DamageSource source =
        attacker instanceof PlayerEntity player
            ? attacker.getDamageSources().playerAttack(player)
            : attacker.getDamageSources().mobAttack(attacker);
    final float dealt =
        EnchantmentHelper.getDamage(
            context.getWorld(),
            attacker.getMainHandStack(),
            vampire,
            source,
            (float) attacker.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE));
    return WindowBlows.scale(vampire, source, dealt);
  }

  private static void arm(final LivingEntity fighter) {
    final ItemStack knife = new ItemStack(GearItems.HUNTING_KNIFE);
    fighter.equipStack(EquipmentSlot.MAINHAND, knife);
    knife.applyAttributeModifiers(
        EquipmentSlot.MAINHAND,
        (attribute, modifier) -> {
          if (fighter.getAttributes().hasAttribute(attribute)) {
            fighter.getAttributeInstance(attribute).overwritePersistentModifier(modifier);
          }
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + 5)
  public void aKnifeDealsSevenToAVampireAndTwentyEightToAHeldOne(final TestContext context) {
    final ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
    final HunterEntity hunter = context.spawnEntity(GuildMobs.HUNTER, new BlockPos(2, 2, 4));
    hunter.setAiDisabled(true);
    TestHunters.unskilled(context, hunter);
    final VampireEntity vampire = context.spawnEntity(NightbornMobs.VAMPIRE, new BlockPos(4, 2, 4));
    vampire.setAiDisabled(true);
    context.runAtTick(
        START,
        () -> {
          arm(player);
          arm(hunter);
          context.assertEquals(blow(context, player, vampire), 7.0F, "a player's knife deals 7");
          context.assertEquals(blow(context, hunter, vampire), 7.0F, "a hunter's knife deals 7");
          Holds.hold(hunter, vampire, HoldKind.STAGGER, HELD_TICKS);
          context.assertTrue(Holds.still(vampire), "the vampire is held");
          context.assertEquals(
              blow(context, player, vampire), 28.0F, "a player's knife deals 28 to a held one");
          context.assertEquals(
              blow(context, hunter, vampire), 28.0F, "a hunter's knife deals 28 to a held one");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = START + 5)
  public void aHuntersRealKnifeBlowOnAHeldVampireBitesFourTimesAsDeep(final TestContext context) {
    final HunterEntity hunter = context.spawnEntity(GuildMobs.HUNTER, new BlockPos(3, 2, 4));
    hunter.setAiDisabled(true);
    TestHunters.unskilled(context, hunter);
    final VampireEntity vampire = context.spawnEntity(NightbornMobs.VAMPIRE, new BlockPos(4, 2, 4));
    vampire.setAiDisabled(true);
    context.runAtTick(
        START,
        () -> {
          hunter.equipStack(EquipmentSlot.MAINHAND, new ItemStack(GearItems.HUNTING_KNIFE));
          vampire.getAttributeInstance(EntityAttributes.GENERIC_ARMOR).setBaseValue(0.0);
          vampire.setHealth(vampire.getMaxHealth());
          context.assertFalse(Holds.still(vampire), "the vampire is free");
          final float before = vampire.getHealth();
          hunter.tryAttack(vampire);
          final float open = before - vampire.getHealth();
          vampire.timeUntilRegen = 0;
          vampire.setHealth(vampire.getMaxHealth());
          Holds.hold(hunter, vampire, HoldKind.STAGGER, HELD_TICKS);
          final float held = vampire.getHealth();
          hunter.tryAttack(vampire);
          final float window = held - vampire.getHealth();
          context.assertTrue(open > 0.0F, "a free vampire is hurt, by " + open);
          context.assertTrue(
              Math.abs(window / open - 4.0F) < 0.01F,
              "a held vampire is hurt four times as much: " + window + " against " + open);
          context.complete();
        });
  }
}
