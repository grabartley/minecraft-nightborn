package com.grahambartley.nightborn.skill;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.grahambartley.nightborn.accessory.WornDamage;
import com.grahambartley.nightborn.accessory.WornStrikes;
import com.grahambartley.nightborn.batform.WingedForm;
import com.grahambartley.nightborn.faction.FeudScale;
import com.grahambartley.nightborn.gear.WindowBlows;
import com.grahambartley.nightborn.mind.BloodTithe;
import com.grahambartley.nightborn.occult.MistForm;
import com.grahambartley.nightborn.seeker.MarkedBlows;
import com.grahambartley.nightborn.slayer.SlayerBlows;
import com.grahambartley.nightborn.trap.PinnedBlows;
import java.util.List;
import java.util.Map;
import java.util.function.UnaryOperator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.world.World;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

@ExtendWith(MinecraftBootstrapExtension.class)
class DamageTakenTest {

  @ParameterizedTest(name = "{0} cut to {1}: {2}")
  @CsvSource({"10, 5, 5", "10, 1, 2", "10, 20, 20", "10, 10, 10"})
  @DisplayName("no mix of reductions takes more than 80% off a blow")
  void floors(final float original, final float reduced, final float taken) {
    assertEquals(taken, DamageTaken.floored(original, reduced), 1.0E-6);
  }

  @ParameterizedTest(name = "{0} doubles and {1} adds 3: {2}")
  @CsvSource({
    "window, slayer, 26",
    "window, pinned, 23",
    "window, worn_strikes, 26",
    "window, marked, 23",
    "pinned, window, 26",
    "marked, window, 26",
    "window, feud, 26"
  })
  @DisplayName("a window blow is raised after slayer and worn strikes, before pinned and marked")
  void windowStepOrder(final String doubles, final String adds, final float taken) {
    final Map<String, UnaryOperator<Float>> steps =
        Map.of(doubles, amount -> amount * 2.0F, adds, amount -> amount + 3.0F);
    final List<MockedStatic<?>> mocks =
        List.of(
            mockStatic(FeudScale.class),
            mockStatic(WornStrikes.class),
            mockStatic(SlayerBlows.class),
            mockStatic(WindowBlows.class),
            mockStatic(PinnedBlows.class),
            mockStatic(MarkedBlows.class),
            mockStatic(WornDamage.class),
            mockStatic(MistForm.class),
            mockStatic(WingedForm.class),
            mockStatic(BloodTithe.class));
    try {
      final UnaryOperator<Float> none = UnaryOperator.identity();
      step(mocks.get(0), "feud", steps, none);
      step(mocks.get(1), "worn_strikes", steps, none);
      step(mocks.get(2), "slayer", steps, none);
      step(mocks.get(3), "window", steps, none);
      step(mocks.get(4), "pinned", steps, none);
      step(mocks.get(5), "marked", steps, none);
      step(mocks.get(6), "worn_damage", steps, none);
      mocks
          .get(7)
          .when(() -> MistForm.harm(any(Entity.class), any(), anyFloat()))
          .thenAnswer(call -> call.getArgument(2));
      mocks.get(8).when(() -> WingedForm.damageTaken(any(Entity.class))).thenReturn(1.0F);
      mocks
          .get(9)
          .when(() -> BloodTithe.share(any(LivingEntity.class), anyFloat()))
          .thenAnswer(call -> call.getArgument(1));
      final LivingEntity victim = mock(LivingEntity.class);
      Mockito.when(victim.getWorld()).thenReturn(mock(World.class));
      assertEquals(taken, DamageTaken.scale(victim, mock(DamageSource.class), 10.0F), 1.0E-4);
    } finally {
      mocks.forEach(MockedStatic::close);
    }
  }

  private static void step(
      final MockedStatic<?> mocked,
      final String name,
      final Map<String, UnaryOperator<Float>> steps,
      final UnaryOperator<Float> none) {
    final UnaryOperator<Float> step = steps.getOrDefault(name, none);
    final MockedStatic.Verification call =
        switch (name) {
          case "feud" -> () -> FeudScale.scale(any(), any(), anyFloat());
          case "worn_strikes" -> () -> WornStrikes.scale(any(), any(), anyFloat());
          case "slayer" -> () -> SlayerBlows.scale(any(), any(), anyFloat());
          case "window" -> () -> WindowBlows.scale(any(), any(), anyFloat());
          case "pinned" -> () -> PinnedBlows.scale(any(), any(), anyFloat());
          case "marked" -> () -> MarkedBlows.scale(any(), any(), anyFloat());
          default -> () -> WornDamage.scale(any(), any(), anyFloat());
        };
    mocked.when(call).thenAnswer(invocation -> step.apply(invocation.<Float>getArgument(2)));
  }
}
