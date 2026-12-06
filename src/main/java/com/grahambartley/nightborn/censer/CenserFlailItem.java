package com.grahambartley.nightborn.censer;

import com.grahambartley.nightborn.gear.HunterWeapons;
import com.grahambartley.nightborn.gear.SmokeRule;
import com.grahambartley.nightborn.trick.TrickWeaponItem;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.StackReference;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ToolMaterial;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ClickType;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;

public class CenserFlailItem extends TrickWeaponItem {

  static final String INCENSE_KEY = "tooltip.nightborn.censer_flail.incense";
  static final String EMPTY_KEY = "tooltip.nightborn.censer_flail.empty";

  public CenserFlailItem(final ToolMaterial material, final String model, final Settings settings) {
    super(material, model, settings);
  }

  @Override
  public void inventoryTick(
      final ItemStack stack,
      final World world,
      final Entity entity,
      final int slot,
      final boolean selected) {
    super.inventoryTick(stack, world, entity, slot, selected);
    if (world instanceof ServerWorld server && !stack.contains(CenserComponents.INCENSE)) {
      HunterWeapons.of(server.getRegistryManager(), stack)
          .smoke()
          .map(SmokeRule::incenseSwings)
          .ifPresent(full -> stack.set(CenserComponents.INCENSE, new Incense(0, full)));
    }
  }

  @Override
  public boolean onClicked(
      final ItemStack stack,
      final ItemStack cursor,
      final Slot slot,
      final ClickType click,
      final PlayerEntity player,
      final StackReference cursorReference) {
    if (click != ClickType.RIGHT || !slot.canTakePartial(player)) {
      return false;
    }
    return IncenseRefill.fill(player, stack, cursor);
  }

  @Override
  public void appendTooltip(
      final ItemStack stack,
      final TooltipContext context,
      final List<Text> tooltip,
      final TooltipType type) {
    tooltip.add(line(CenserComponents.incense(stack)));
    super.appendTooltip(stack, context, tooltip, type);
  }

  public static Text line(final Incense incense) {
    return incense.burning()
        ? Text.translatable(INCENSE_KEY, incense.left(), incense.full()).formatted(Formatting.GOLD)
        : Text.translatable(EMPTY_KEY).formatted(Formatting.DARK_GRAY);
  }
}
