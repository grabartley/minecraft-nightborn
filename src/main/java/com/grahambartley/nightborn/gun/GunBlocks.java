package com.grahambartley.nightborn.gun;

import com.grahambartley.nightborn.Nightborn;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class GunBlocks {

  static final int FLASH_LIGHT = 15;

  public static final Block MUZZLE_FLASH =
      Registry.register(
          Registries.BLOCK,
          Identifier.of(Nightborn.MOD_ID, "muzzle_flash"),
          new MuzzleFlashBlock(
              AbstractBlock.Settings.create()
                  .replaceable()
                  .noCollision()
                  .dropsNothing()
                  .luminance(state -> FLASH_LIGHT)
                  .pistonBehavior(PistonBehavior.DESTROY)));

  private GunBlocks() {}

  public static void register() {}
}
