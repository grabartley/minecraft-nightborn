package com.grahambartley.nightborn.client;

import com.grahambartley.nightborn.Nightborn;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

public final class HealthBar {

  static final Identifier FRAME = Identifier.of(Nightborn.MOD_ID, "hud/health_bar_frame");
  static final Identifier FILL = Identifier.of(Nightborn.MOD_ID, "hud/health_bar_fill");
  static final Identifier WOUND = Identifier.of(Nightborn.MOD_ID, "hud/health_bar_wound");
  static final Identifier ABSORPTION = Identifier.of(Nightborn.MOD_ID, "hud/health_bar_absorption");
  static final Identifier FLASH = Identifier.of(Nightborn.MOD_ID, "hud/health_bar_flash");
  static final int WIDTH = 81;
  static final int HEIGHT = 9;
  static final int TEXT_COLOUR = 0xF2E6D0;

  private HealthBar() {}

  public static void draw(
      final DrawContext context,
      final int x,
      final int y,
      final float health,
      final float shownHealth,
      final float maxHealth,
      final float absorption,
      final boolean blinking) {
    final HealthBarLayout layout = HealthBarLayout.of(health, shownHealth, maxHealth, absorption);
    context.drawGuiTexture(FRAME, x, y, WIDTH, HEIGHT);
    int from = HealthBarLayout.LEFT;
    from = segment(context, FILL, x, y, from, layout.health());
    from = segment(context, WOUND, x, y, from, layout.wound());
    segment(context, ABSORPTION, x, y, from, layout.absorption());
    if (blinking) {
      context.drawGuiTexture(FLASH, x, y, WIDTH, HEIGHT);
    }
    final MinecraftClient client = MinecraftClient.getInstance();
    final String label = HealthBarLayout.label(health + Math.max(0.0F, absorption));
    context.drawTextWithShadow(
        client.textRenderer,
        label,
        x + (WIDTH - client.textRenderer.getWidth(label)) / 2,
        y + 1,
        TEXT_COLOUR);
  }

  private static int segment(
      final DrawContext context,
      final Identifier sprite,
      final int x,
      final int y,
      final int from,
      final int width) {
    if (width > 0) {
      context.drawGuiTexture(sprite, WIDTH, HEIGHT, from, 0, x + from, y, width, HEIGHT);
    }
    return from + width;
  }
}
