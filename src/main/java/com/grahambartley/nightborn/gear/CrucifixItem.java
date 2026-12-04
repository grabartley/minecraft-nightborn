package com.grahambartley.nightborn.gear;

import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.ward.CrucifixRaising;
import net.minecraft.block.Block;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class CrucifixItem extends BlockItem {

  public CrucifixItem(final Block wallBlock, final Settings settings) {
    super(wallBlock, settings);
  }

  @Override
  public String getTranslationKey() {
    return this.getOrCreateTranslationKey();
  }

  @Override
  public ActionResult useOnBlock(final ItemUsageContext context) {
    final ActionResult hung = super.useOnBlock(context);
    return hung.isAccepted() ? hung : ActionResult.PASS;
  }

  @Override
  public TypedActionResult<ItemStack> use(
      final World world, final PlayerEntity user, final Hand hand) {
    final ItemStack stack = user.getStackInHand(hand);
    return CrucifixRaising.raise(user, hand, ServerConfigService.current().wards())
        ? TypedActionResult.consume(stack)
        : TypedActionResult.pass(stack);
  }
}
