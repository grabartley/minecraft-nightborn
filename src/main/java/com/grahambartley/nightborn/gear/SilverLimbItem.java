package com.grahambartley.nightborn.gear;

import com.grahambartley.nightborn.dismember.LimbKind;
import com.grahambartley.nightborn.dismember.SilverLimbs;
import com.grahambartley.nightborn.vampire.Vampires;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public final class SilverLimbItem extends Item {

  static final String NOTHING_TO_FIT = "message.nightborn.silver_limb.nothing_to_fit";
  static final String VAMPIRE = "message.nightborn.silver_limb.vampire";

  private final LimbKind kind;

  public SilverLimbItem(final LimbKind kind, final Settings settings) {
    super(settings);
    this.kind = kind;
  }

  public LimbKind kind() {
    return kind;
  }

  @Override
  public TypedActionResult<ItemStack> use(
      final World world, final PlayerEntity user, final Hand hand) {
    final ItemStack stack = user.getStackInHand(hand);
    if (world.isClient()) {
      return SilverLimbs.fits(user, kind).isPresent()
          ? TypedActionResult.success(stack)
          : TypedActionResult.fail(stack);
    }
    if (SilverLimbs.fit(user, kind).isEmpty()) {
      user.sendMessage(
          Text.translatable(Vampires.isVampire(user) ? VAMPIRE : NOTHING_TO_FIT), true);
      return TypedActionResult.fail(stack);
    }
    stack.decrementUnlessCreative(1, user);
    return TypedActionResult.success(stack);
  }
}
