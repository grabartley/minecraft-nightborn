package com.grahambartley.nightborn.sound;

import com.grahambartley.nightborn.Nightborn;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.random.Random;

public final class NightbornSounds {

  public static final SoundEvent DRINK = register("entity.vampire.drink");
  public static final SoundEvent SIZZLE = register("entity.vampire.sizzle");
  public static final SoundEvent STAKE_HIT = register("item.stake.hit");
  public static final SoundEvent SILVER_HIT = register("item.silver.hit");
  public static final SoundEvent WINDOW_BLOW = register("item.window_blow");
  public static final SoundEvent HAND_CROSSBOW_INTERRUPT = register("item.hand_crossbow.interrupt");
  public static final float PISTOL_SHOT_BLOCKS = 48.0F;
  public static final SoundEvent PISTOL_SHOT =
      register("item.wheellock_pistol.shot", PISTOL_SHOT_BLOCKS);
  public static final SoundEvent PISTOL_PRIME = register("item.wheellock_pistol.prime");
  public static final SoundEvent PISTOL_SEAT = register("item.wheellock_pistol.seat");
  public static final SoundEvent PISTOL_RAM = register("item.wheellock_pistol.ram");
  public static final SoundEvent PISTOL_PRIME_FOULED =
      register("item.wheellock_pistol.prime_fouled");
  public static final SoundEvent PISTOL_SEAT_FOULED = register("item.wheellock_pistol.seat_fouled");
  public static final SoundEvent PISTOL_RAM_FOULED = register("item.wheellock_pistol.ram_fouled");
  public static final float MUSKETOON_SHOT_BLOCKS = 64.0F;
  public static final SoundEvent MUSKETOON_SHOT =
      register("item.musketoon.shot", MUSKETOON_SHOT_BLOCKS);
  public static final SoundEvent MUSKETOON_PRIME = register("item.musketoon.prime");
  public static final SoundEvent MUSKETOON_SEAT = register("item.musketoon.seat");
  public static final SoundEvent MUSKETOON_RAM = register("item.musketoon.ram");
  public static final SoundEvent MUSKETOON_PRIME_FOULED = register("item.musketoon.prime_fouled");
  public static final SoundEvent MUSKETOON_SEAT_FOULED = register("item.musketoon.seat_fouled");
  public static final SoundEvent MUSKETOON_RAM_FOULED = register("item.musketoon.ram_fouled");
  public static final SoundEvent GUN_MISFIRE = register("item.gun.misfire");
  public static final SoundEvent GUN_CLICK = register("item.gun.click");
  public static final SoundEvent GUN_POWDER = register("item.gun.powder");
  public static final SoundEvent GUN_CLEAN = register("item.gun.clean");
  public static final SoundEvent HOLY_WATER_HISS = register("item.holy_water.hiss");
  public static final SoundEvent COFFIN_OPEN = register("block.coffin.open");
  public static final SoundEvent COFFIN_CLOSE = register("block.coffin.close");
  public static final SoundEvent STONE_COFFIN_OPEN = register("block.stone_coffin.open");
  public static final SoundEvent STONE_COFFIN_CLOSE = register("block.stone_coffin.close");
  public static final SoundEvent MUSIC_GOTHIC = register("music.gothic");
  public static final SoundEvent MUSIC_BOSS_ELDEST = register("music.boss.eldest");
  public static final SoundEvent MUSIC_BOSS_ELDEST_FINAL = register("music.boss.eldest_final");
  public static final SoundEvent BOSS_ELDEST_ORGAN = register("boss.eldest.organ");
  public static final SoundEvent BLEEDING_DRIP = register("entity.bleeding.drip");
  public static final SoundEvent TRICK_REFUSED = register("item.trick_weapon.refused");
  public static final SoundEvent SAW_BLADE_OPEN = register("item.saw_blade.open");
  public static final SoundEvent SAW_BLADE_CLOSE = register("item.saw_blade.close");
  public static final SoundEvent SAW_BLADE_BITE = register("item.saw_blade.bite");
  public static final SoundEvent SILVER_CHAIN_UNCOIL = register("item.silver_chain.uncoil");
  public static final SoundEvent SILVER_CHAIN_COIL = register("item.silver_chain.coil");
  public static final SoundEvent SILVER_CHAIN_LASH = register("item.silver_chain.lash");
  public static final SoundEvent SILVER_CHAIN_WINDUP = register("item.silver_chain.windup");
  public static final SoundEvent SILVER_CHAIN_RUN_OUT = register("item.silver_chain.run_out");
  public static final SoundEvent SILVER_CHAIN_BITE = register("item.silver_chain.bite");
  public static final SoundEvent SILVER_CHAIN_DRAG = register("item.silver_chain.drag");
  public static final SoundEvent BOAR_SPEAR_OPEN = register("item.boar_spear.open");
  public static final SoundEvent BOAR_SPEAR_CLOSE = register("item.boar_spear.close");
  public static final SoundEvent BOAR_SPEAR_THRUST = register("item.boar_spear.thrust");
  public static final SoundEvent BOAR_SPEAR_STOP = register("item.boar_spear.stop");
  public static final SoundEvent CENSER_FLAIL_LET_OUT = register("item.censer_flail.let_out");
  public static final SoundEvent CENSER_FLAIL_DRAW_IN = register("item.censer_flail.draw_in");
  public static final SoundEvent CENSER_FLAIL_STRIKE = register("item.censer_flail.strike");
  public static final SoundEvent CENSER_FLAIL_HISS = register("item.censer_flail.hiss");
  public static final SoundEvent CENSER_FLAIL_KINDLE = register("item.censer_flail.kindle");
  public static final SoundEvent CRUCIFIX_RAISE = register("item.crucifix.raise");
  public static final SoundEvent CRUCIFIX_LOWER = register("item.crucifix.lower");

  private NightbornSounds() {}

  public static void initialize() {}

  public static float variedPitch(final Random random) {
    return 0.9F + random.nextFloat() * 0.2F;
  }

  public static SoundEvent register(final String path) {
    final Identifier id = Identifier.of(Nightborn.MOD_ID, path);
    return Registry.register(Registries.SOUND_EVENT, id, SoundEvent.of(id));
  }

  public static SoundEvent register(final String path, final float blocks) {
    final Identifier id = Identifier.of(Nightborn.MOD_ID, path);
    return Registry.register(Registries.SOUND_EVENT, id, SoundEvent.of(id, blocks));
  }
}
