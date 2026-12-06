package com.grahambartley.nightborn.trick;

import java.util.List;
import java.util.Optional;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ToolItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.util.GeckoLibUtil;

public class TrickWeaponItem extends ToolItem implements GeoItem {

  static final String CONTROLLER = "hinge";

  private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

  private final String model;

  public TrickWeaponItem(final ToolMaterial material, final String model, final Settings settings) {
    super(material, settings);
    this.model = model;
  }

  public String model() {
    return model;
  }

  public boolean lit(final ItemStack stack) {
    return false;
  }

  @Override
  public void inventoryTick(
      final ItemStack stack,
      final World world,
      final Entity entity,
      final int slot,
      final boolean selected) {
    if (world instanceof ServerWorld server) {
      GeoItem.getOrAssignId(stack, server);
      TrickStamp.stamp(stack, server.getRegistryManager());
    }
  }

  @Override
  public boolean canMine(
      final BlockState state, final World world, final BlockPos pos, final PlayerEntity miner) {
    return !miner.isCreative();
  }

  @Override
  public boolean postHit(
      final ItemStack stack, final LivingEntity target, final LivingEntity attacker) {
    return true;
  }

  @Override
  public void postDamageEntity(
      final ItemStack stack, final LivingEntity target, final LivingEntity attacker) {
    stack.damage(1, attacker, EquipmentSlot.MAINHAND);
  }

  @Override
  public void appendTooltip(
      final ItemStack stack,
      final TooltipContext context,
      final List<Text> tooltip,
      final TooltipType type) {
    TrickTooltip.append(stack, tooltip);
  }

  @Override
  public void registerControllers(final AnimatableManager.ControllerRegistrar controllers) {
    controllers.add(
        new AnimationController<>(
            this,
            CONTROLLER,
            0,
            state -> {
              final ItemStack stack = state.getData(DataTickets.ITEMSTACK);
              return state.setAndContinue(
                  TrickHinge.next(
                      state.getController().getCurrentRawAnimation(),
                      stack == null ? TrickForm.SHORT : TrickComponents.form(stack),
                      stack == null ? Optional.empty() : TrickComponents.changing(stack)));
            }));
  }

  @Override
  public AnimatableInstanceCache getAnimatableInstanceCache() {
    return cache;
  }
}
