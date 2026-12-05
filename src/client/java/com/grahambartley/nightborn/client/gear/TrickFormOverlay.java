package com.grahambartley.nightborn.client.gear;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.trick.TrickComponents;
import com.grahambartley.nightborn.trick.TrickForm;
import com.grahambartley.nightborn.trick.TrickWeaponItem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

public final class TrickFormOverlay {

  static final Identifier MARK = Identifier.of(Nightborn.MOD_ID, "hud/trick_long_form");
  static final int SIZE = 8;
  static final int Z = 200;

  private TrickFormOverlay() {}

  public static boolean marked(final boolean trick, final TrickForm form) {
    return trick && form == TrickForm.LONG;
  }

  public static void draw(
      final DrawContext context, final ItemStack stack, final int x, final int y) {
    if (!marked(stack.getItem() instanceof TrickWeaponItem, TrickComponents.form(stack))) {
      return;
    }
    context.getMatrices().push();
    context.getMatrices().translate(0.0F, 0.0F, Z);
    context.drawGuiTexture(MARK, x, y, SIZE, SIZE);
    context.getMatrices().pop();
  }
}
