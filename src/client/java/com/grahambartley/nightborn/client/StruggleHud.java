package com.grahambartley.nightborn.client;

import com.grahambartley.nightborn.client.gore.HeldVictims;
import com.grahambartley.nightborn.feeding.BiteGrip;
import com.grahambartley.nightborn.feeding.BiteGrips;
import java.util.Optional;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.LivingEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class StruggleHud {

  static final Identifier BACKGROUND = Identifier.ofVanilla("boss_bar/red_background");
  static final Identifier PROGRESS = Identifier.ofVanilla("boss_bar/red_progress");
  static final String HELD = "nightborn.feeding.held";
  static final String PROMPT = "nightborn.feeding.struggle_prompt";
  static final String VICTIM_STRUGGLES = "nightborn.feeding.victim_struggles";

  private StruggleHud() {}

  public static void render(final DrawContext context, final RenderTickCounter tickCounter) {
    final MinecraftClient client = MinecraftClient.getInstance();
    final ClientPlayerEntity player = client.player;
    if (player == null || client.options.hudHidden) {
      return;
    }
    final Optional<BiteGrip> own = BiteGrips.of(player);
    if (own.isPresent()) {
      final BiteGrip grip = own.get();
      draw(
          context,
          client,
          grip.struggles()
              ? Text.translatable(PROMPT, client.options.jumpKey.getBoundKeyLocalizedText())
              : Text.translatable(HELD),
          grip.struggles(),
          grip.share());
      return;
    }
    final Optional<LivingEntity> victim = HeldVictims.heldByMe(client);
    victim
        .flatMap(held -> BiteGrips.of(held).map(grip -> new Shown(held, grip)))
        .filter(shown -> shown.grip().struggles())
        .ifPresent(
            shown ->
                draw(
                    context,
                    client,
                    Text.translatable(VICTIM_STRUGGLES, shown.victim().getDisplayName()),
                    true,
                    shown.grip().share()));
  }

  private static void draw(
      final DrawContext context,
      final MinecraftClient client,
      final Text label,
      final boolean bar,
      final float share) {
    final StruggleBarLayout layout =
        StruggleBarLayout.of(
            context.getScaledWindowWidth(), context.getScaledWindowHeight(), share);
    context.drawCenteredTextWithShadow(
        client.textRenderer,
        label,
        context.getScaledWindowWidth() / 2,
        layout.textY(),
        VampireHud.TEXT_COLOUR);
    if (!bar) {
      return;
    }
    context.drawGuiTexture(
        BACKGROUND, layout.x(), layout.y(), StruggleBarLayout.WIDTH, StruggleBarLayout.HEIGHT);
    if (layout.fill() > 0) {
      context.drawGuiTexture(
          PROGRESS,
          StruggleBarLayout.WIDTH,
          StruggleBarLayout.HEIGHT,
          0,
          0,
          layout.x(),
          layout.y(),
          layout.fill(),
          StruggleBarLayout.HEIGHT);
    }
  }

  private record Shown(LivingEntity victim, BiteGrip grip) {}
}
