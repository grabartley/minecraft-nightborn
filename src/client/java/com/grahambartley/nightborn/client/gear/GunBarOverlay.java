package com.grahambartley.nightborn.client.gear;

import com.grahambartley.nightborn.client.SyncedServerConfig;
import com.grahambartley.nightborn.config.GunSettings;
import com.grahambartley.nightborn.gun.GunComponents;
import com.grahambartley.nightborn.gun.GunItem;
import com.grahambartley.nightborn.gun.GunState;
import com.grahambartley.nightborn.gun.Gunfire;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.item.ItemStack;

public final class GunBarOverlay {

  static final int BACK = 0xFF000000;
  static final int POWDER = 0xFFB8B0A0;
  static final int SOOT = 0xFF6B4A2E;
  static final int Z = 200;

  private GunBarOverlay() {}

  public static void draw(
      final DrawContext context, final ItemStack stack, final int x, final int y) {
    if (!(stack.getItem() instanceof GunItem gun)) {
      return;
    }
    final GunSettings settings = SyncedServerConfig.get().guns();
    final GunState state = GunComponents.state(stack);
    context.getMatrices().push();
    context.getMatrices().translate(0.0F, 0.0F, Z);
    final int marks = GunBars.marks(state.powder(), gun.profile(settings).shotsPerPowder());
    for (int mark = 0; mark < marks; mark++) {
      final int left = x + 2 + mark * 3;
      context.fill(RenderLayer.getGuiOverlay(), left, y + 15, left + 2, y + 16, POWDER);
    }
    final int fouled = GunBars.fouledWidth(Gunfire.fouling(stack, settings).share(state.fouling()));
    if (fouled > 0) {
      context.fill(RenderLayer.getGuiOverlay(), x + 2, y + 11, x + 15, y + 13, BACK);
      context.fill(RenderLayer.getGuiOverlay(), x + 2, y + 11, x + 2 + fouled, y + 12, SOOT);
    }
    context.getMatrices().pop();
  }
}
