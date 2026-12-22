package com.grahambartley.nightborn.feeding;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import net.minecraft.block.Blocks;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class WitnessSightTest {

  private static final float SOUTH = 0.0F;
  private static final float NORTH = 180.0F;
  private static final double RANGE = 16.0;
  private static final double EYES = 1.62;

  @ParameterizedTest(name = "alive {0}, asleep {1}, facing {2}, {3} blocks off, wall {4}: {5}")
  @CsvSource({
    "true, false, true, 10, false, true",
    "false, false, true, 10, false, false",
    "true, true, true, 10, false, false",
    "true, false, false, 10, false, false",
    "true, false, true, 17, false, false",
    "true, false, true, 10, true, false"
  })
  @DisplayName("only an awake watcher facing the vampire, in range with a clear view, sees it")
  void sees(
      final boolean alive,
      final boolean asleep,
      final boolean facing,
      final double distance,
      final boolean wall,
      final boolean sees) {
    final VillagerEntity watcher = mock(VillagerEntity.class);
    when(watcher.isAlive()).thenReturn(alive);
    when(watcher.isSleeping()).thenReturn(asleep);
    when(watcher.getEyePos()).thenReturn(new Vec3d(0.5, EYES, 0.5));
    when(watcher.getHeadYaw()).thenReturn(facing ? SOUTH : NORTH);
    assertEquals(sees, WitnessSight.sees(watcher, vampire(distance, world(wall)), RANGE));
  }

  private static PlayerEntity vampire(final double distance, final World world) {
    final PlayerEntity vampire = mock(PlayerEntity.class);
    when(vampire.isAlive()).thenReturn(true);
    when(vampire.getWorld()).thenReturn(world);
    when(vampire.getPos()).thenReturn(new Vec3d(0.5, 0.0, 0.5 + distance));
    when(vampire.getEyePos()).thenReturn(new Vec3d(0.5, EYES, 0.5 + distance));
    return vampire;
  }

  private static World world(final boolean wall) {
    final World world = mock(World.class);
    when(world.getBlockState(any(BlockPos.class)))
        .thenAnswer(
            call -> {
              final BlockPos pos = call.getArgument(0);
              return wall && pos.getZ() == 5
                  ? Blocks.STONE.getDefaultState()
                  : Blocks.AIR.getDefaultState();
            });
    when(world.raycastBlock(any(), any(), any(), any(), any())).thenCallRealMethod();
    return world;
  }
}
