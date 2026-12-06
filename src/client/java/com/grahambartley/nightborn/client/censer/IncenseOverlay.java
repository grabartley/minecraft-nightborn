package com.grahambartley.nightborn.client.censer;

import com.grahambartley.nightborn.censer.CenserComponents;
import com.grahambartley.nightborn.censer.CenserFlailItem;
import com.grahambartley.nightborn.censer.Incense;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.item.ItemStack;

public final class IncenseOverlay {

  static final int EMBER = 0xFFE39A3B;
  static final int Z = 200;

  private IncenseOverlay() {}

  public static int marks(final Incense incense) {
    return incense.marks();
  }

  public static void draw(
      final DrawContext context, final ItemStack stack, final int x, final int y) {
    if (!(stack.getItem() instanceof CenserFlailItem)) {
      return;
    }
    final int marks = marks(CenserComponents.incense(stack));
    if (marks == 0) {
      return;
    }
    context.getMatrices().push();
    context.getMatrices().translate(0.0F, 0.0F, Z);
    for (int mark = 0; mark < marks; mark++) {
      final int left = x + 2 + mark * 3;
      context.fill(RenderLayer.getGuiOverlay(), left, y + 15, left + 2, y + 16, EMBER);
    }
    context.getMatrices().pop();
  }
}
