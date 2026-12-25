package com.grahambartley.nightborn.fight;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.dismember.BodyRuleData;
import com.grahambartley.nightborn.gear.Staking;
import com.grahambartley.nightborn.gear.VampireBane;
import com.grahambartley.nightborn.gear.WindowBlows;
import com.grahambartley.nightborn.gun.Guns;
import com.grahambartley.nightborn.vampire.NightbornDamage;
import com.grahambartley.shared.guns.api.GunShooting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

public final class BlowReading {

  public static final TagKey<Item> SEVERING_WEAPONS =
      TagKey.of(RegistryKeys.ITEM, Identifier.of(Nightborn.MOD_ID, "severing_weapons"));
  public static final TagKey<Item> WINDOW_SEVERING_WEAPONS =
      TagKey.of(RegistryKeys.ITEM, Identifier.of(Nightborn.MOD_ID, "window_severing_weapons"));
  public static final TagKey<DamageType> SEVERING =
      TagKey.of(RegistryKeys.DAMAGE_TYPE, Identifier.of(Nightborn.MOD_ID, "severing"));
  public static final TagKey<DamageType> NEVER_SEVERS =
      TagKey.of(RegistryKeys.DAMAGE_TYPE, Identifier.of(Nightborn.MOD_ID, "never_severs"));
  public static final TagKey<EntityType<?>> NEVER_SEVERING_SHOTS =
      TagKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of(Nightborn.MOD_ID, "never_severing_shots"));

  private BlowReading() {}

  public static Blow read(final DamageSource source, final LivingEntity victim) {
    final Cutting cutting = BodyRuleData.cutting(source.getAttacker());
    final boolean stake = Staking.staked(source);
    final Entity direct = source.getSource();
    final boolean marked = source.isIn(SEVERING);
    return new Blow(
        source.isOf(NightbornDamage.BITE),
        stake,
        VampireBane.isSilverBlow(source),
        cutting.severing(
            marked,
            edged(
                VampireBane.meleeWith(source, SEVERING_WEAPONS),
                VampireBane.meleeWith(source, WINDOW_SEVERING_WEAPONS),
                WindowBlows.landedBy(victim, source)),
            source.isDirect() && source.isIn(NightbornDamage.WEAPON_BLOWS)),
        barred(
            cutting,
            marked,
            stake || source.isIn(NEVER_SEVERS),
            direct != null && direct.getType().isIn(NEVER_SEVERING_SHOTS)
                || singleBall(source, victim),
            source.isDirect()
                && direct instanceof PlayerEntity player
                && player.getMainHandStack().isEmpty(),
            source.getAttacker() != null,
            blast(source)),
        direct != null && GunShooting.round(direct).isPresent());
  }

  private static boolean singleBall(final DamageSource source, final LivingEntity victim) {
    return GunShooting.hit(source)
        .filter(hit -> !Guns.scatters(victim.getWorld(), hit.gun()))
        .isPresent();
  }

  public static boolean edged(
      final boolean severingWeapon, final boolean windowWeapon, final boolean window) {
    return severingWeapon || windowWeapon && window;
  }

  public static boolean blast(final DamageSource source) {
    return source.isIn(DamageTypeTags.IS_EXPLOSION);
  }

  static boolean barred(
      final Cutting cutting,
      final boolean marked,
      final boolean neverSevers,
      final boolean neverSeveringShot,
      final boolean fist,
      final boolean struck,
      final boolean blast) {
    return cutting.bars(marked) || neverSevers || neverSeveringShot || fist || !(struck || blast);
  }
}
