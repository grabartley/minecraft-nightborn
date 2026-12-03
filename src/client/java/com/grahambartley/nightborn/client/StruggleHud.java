package com.grahambartley.nightborn.client;

import com.grahambartley.nightborn.feeding.BiteGrip;
import com.grahambartley.nightborn.feeding.BiteGrips;
import java.util.Optional;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class StruggleHud {

  static final Identifier BACKGROUND = Identifier.ofVanilla("boss_bar/red_background");
  static final Identifier PROGRESS = Identifier.ofVanilla("boss_bar/red_progress");

  private StruggleHud() {}

  public static void render(final DrawContext context, final RenderTickCounter tickCounter) {
    final MinecraftClient client = MinecraftClient.getInstance();
    final ClientPlayerEntity player = client.player;
    if (player == null || client.options.hudHidden) {
      return;
    }
    final Optional<BiteGrip> own = BiteGrips.heldBy(player);
    final Optional<HeldGrips.Held> victim = HeldGrips.heldByMe();
    final Optional<StruggleLabel> label =
        StruggleLabel.of(own.map(BiteGrip::struggles), victim.map(held -> held.grip().struggles()));
    if (label.isEmpty()) {
      return;
    }
    final Text text =
        switch (label.get()) {
          case PROMPT ->
              Text.translatable(
                  label.get().key(), client.options.jumpKey.getBoundKeyLocalizedText());
          case HELD -> Text.translatable(label.get().key());
          case VICTIM_STRUGGLES ->
              Text.translatable(label.get().key(), victim.orElseThrow().victim().getDisplayName());
        };
    draw(
        context,
        client,
        text,
        label.get().bar(),
        own.map(BiteGrip::share).orElseGet(() -> victim.orElseThrow().grip().share()));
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
}
