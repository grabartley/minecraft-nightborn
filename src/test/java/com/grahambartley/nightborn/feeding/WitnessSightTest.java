package com.grahambartley.nightborn.feeding;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.block.Blocks;
import net.minecraft.entity.ai.brain.Brain;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class WitnessSightTest {

  private enum Cover {
    NONE,
    EYES_HIDDEN,
    WALL;

    private boolean fills(final BlockPos pos) {
      return pos.getZ() == 5 && (this == WALL || this == EYES_HIDDEN && pos.getY() == 1);
    }
  }

  private static final Path SEE_THROUGH =
      Path.of("src/main/resources/data/nightborn/tags/block/see_through.json");
  private static final float SOUTH = 0.0F;
  private static final float NORTH = 180.0F;
  private static final int RANGE = 16;
  private static final double EYES = 1.62;

  @ParameterizedTest(name = "alive {0}, asleep {1}, facing {2}, {3} blocks off, cover {4}: {5}")
  @CsvSource({
    "true, false, true, 10, NONE, true",
    "false, false, true, 10, NONE, false",
    "true, true, true, 10, NONE, false",
    "true, false, false, 10, NONE, false",
    "true, false, true, 17, NONE, false",
    "true, false, true, 10, EYES_HIDDEN, true",
    "true, false, true, 10, WALL, false"
  })
  @DisplayName(
      "an awake watcher facing the vampire sees its eyes or feet, in range and in the open")
  void sees(
      final boolean alive,
      final boolean asleep,
      final boolean facing,
      final double distance,
      final Cover cover,
      final boolean sees) {
    final VillagerEntity watcher = watcher(facing);
    when(watcher.isAlive()).thenReturn(alive);
    when(watcher.isSleeping()).thenReturn(asleep);
    assertEquals(sees, WitnessSight.sees(watcher, vampire(distance, world(cover)), RANGE));
  }

  @Test
  @DisplayName("nobody sees a player in Creative")
  void creative() {
    final PlayerEntity vampire = vampire(10, world(Cover.NONE));
    when(vampire.isCreative()).thenReturn(true);
    assertEquals(false, WitnessSight.sees(watcher(true), vampire, RANGE));
  }

  @ParameterizedTest(name = "cover {0}: {1}")
  @CsvSource({"NONE, true", "WALL, false"})
  @DisplayName(
      "a watcher running from the vampire still sees it behind them, but not through walls")
  void fleeing(final Cover cover, final boolean sees) {
    final PlayerEntity vampire = vampire(10, world(cover));
    final VillagerEntity watcher = watcher(false);
    when(watcher.getBrain().hasMemoryModuleWithValue(MemoryModuleType.HURT_BY_ENTITY, vampire))
        .thenReturn(true);
    assertEquals(sees, WitnessSight.sees(watcher, vampire, RANGE));
  }

  @Test
  @DisplayName("the victim is not a witness to its own bite, and only the asked for watchers count")
  void watching() {
    final ServerWorld world = world(Cover.NONE);
    final PlayerEntity vampire = vampire(10, world);
    final VillagerEntity victim = watcher(true);
    final VillagerEntity witness = watcher(true);
    final VillagerEntity ignored = watcher(true);
    when(world.getEntitiesByClass(any(), any(Box.class), any()))
        .thenAnswer(
            call -> {
              final Predicate<VillagerEntity> wanted = call.getArgument(2);
              return List.of(victim, witness, ignored).stream().filter(wanted).toList();
            });
    assertEquals(
        List.of(witness),
        WitnessSight.watching(
            world, VillagerEntity.class, vampire, victim, RANGE, watcher -> watcher != ignored));
    assertEquals(
        List.of(),
        WitnessSight.watching(world, VillagerEntity.class, vampire, null, 0, watcher -> true));
  }

  @Test
  @DisplayName("watchers see through iron bars, glass and what HeistCraft's watchers see through")
  void seeThrough() throws IOException {
    assertEquals("nightborn:see_through", WitnessSight.SEE_THROUGH.id().toString());
    assertEquals(
        List.of(
            "minecraft:iron_bars",
            "#c:glass_blocks/cheap",
            "#c:glass_panes",
            "#heistcraft:see_through"),
        JsonParser.parseString(Files.readString(SEE_THROUGH))
            .getAsJsonObject()
            .getAsJsonArray("values")
            .asList()
            .stream()
            .map(entry -> entry.isJsonObject() ? entry.getAsJsonObject().get("id") : entry)
            .map(JsonElement::getAsString)
            .toList());
  }

  @SuppressWarnings("unchecked")
  private static VillagerEntity watcher(final boolean facing) {
    final VillagerEntity watcher = mock(VillagerEntity.class);
    final Brain<VillagerEntity> brain = mock(Brain.class);
    when(watcher.getBrain()).thenReturn(brain);
    when(watcher.isAlive()).thenReturn(true);
    when(watcher.getEyePos()).thenReturn(new Vec3d(0.5, EYES, 0.5));
    when(watcher.getHeadYaw()).thenReturn(facing ? SOUTH : NORTH);
    return watcher;
  }

  private static PlayerEntity vampire(final double distance, final ServerWorld world) {
    final PlayerEntity vampire = mock(PlayerEntity.class);
    final Vec3d feet = new Vec3d(0.5, 0.0, 0.5 + distance);
    when(vampire.isAlive()).thenReturn(true);
    when(vampire.getWorld()).thenReturn(world);
    when(vampire.getPos()).thenReturn(feet);
    when(vampire.getEyePos()).thenReturn(feet.add(0.0, EYES, 0.0));
    when(vampire.getBoundingBox()).thenReturn(Box.of(feet, 0.6, 1.8, 0.6));
    return vampire;
  }

  private static ServerWorld world(final Cover cover) {
    final ServerWorld world = mock(ServerWorld.class);
    when(world.getBlockState(any(BlockPos.class)))
        .thenAnswer(
            call ->
                (cover.fills(call.getArgument(0)) ? Blocks.STONE : Blocks.AIR).getDefaultState());
    when(world.raycastBlock(any(), any(), any(), any(), any())).thenCallRealMethod();
    return world;
  }
}
