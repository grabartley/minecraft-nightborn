package com.grahambartley.nightborn.balance;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

final class SceneBuilder {

  private SceneBuilder() {}

  static void build(final ServerWorld world, final BlockPos origin, final Scene scene) {
    for (int x = SceneLayout.MIN_X; x <= SceneLayout.MAX_X; x++) {
      for (int z = SceneLayout.MIN_Z; z <= SceneLayout.MAX_Z; z++) {
        for (int y = 0; y <= SceneLayout.TOP; y++) {
          final BlockPos pos = origin.add(x, y, z);
          final BlockState state = state(SceneLayout.cell(scene, x, y, z));
          if (!world.getBlockState(pos).equals(state)) {
            world.setBlockState(pos, state);
          }
        }
      }
    }
  }

  static Box bounds(final BlockPos origin) {
    return new Box(
        origin.getX() + SceneLayout.MIN_X - 2,
        origin.getY() - 2,
        origin.getZ() + SceneLayout.MIN_Z - 2,
        origin.getX() + SceneLayout.MAX_X + 3,
        origin.getY() + SceneLayout.TOP + 3,
        origin.getZ() + SceneLayout.MAX_Z + 3);
  }

  private static BlockState state(final SceneLayout.Cell cell) {
    return switch (cell) {
      case FLOOR -> Blocks.STONE.getDefaultState();
      case WALL -> Blocks.STONE_BRICKS.getDefaultState();
      case AIR -> Blocks.AIR.getDefaultState();
    };
  }
}
